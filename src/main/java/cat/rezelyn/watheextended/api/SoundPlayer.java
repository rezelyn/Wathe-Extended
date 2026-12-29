package cat.rezelyn.watheextended.api;

import cat.rezelyn.watheextended.WatheExtended;
import dev.doctor4t.wathe.index.WatheSounds;
import dev.doctor4t.wathe.util.Scheduler;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

/**
 * Plays sounds for selected players or at a position in the world.
 */
public final class SoundPlayer {
    public static final float ABILITY_VOLUME = 0.25f;
    public static final float TRAP_VOLUME = 0.15f;
    public static final float SHIELD_VOLUME = 1f;
    public static final float TAPE_VOLUME = 0.25f;
    public static final float NOTICE_VOLUME = 0.5f;

    public static final float GUNFIRE_RANGE = 40f;
    public static final float GRENADE_RANGE = 40f;

    private SoundPlayer() {
    }

    public static float maxRange(Identifier sound) {
        if (WatheSounds.ITEM_REVOLVER_SHOOT.getId().equals(sound)) return GUNFIRE_RANGE;
        if (WatheSounds.ITEM_GRENADE_EXPLODE.getId().equals(sound)) return GRENADE_RANGE;

        return Float.MAX_VALUE;
    }

    public static void toPlayer(ServerPlayerEntity player, SoundEvent sound, float volume, float pitch) {
        toPlayer(player, sound, SoundCategory.MASTER, volume, pitch);
    }

    public static void toPlayer(
            ServerPlayerEntity player,
            SoundEvent sound,
            SoundCategory category,
            float volume,
            float pitch) {
        ServerPlayNetworking.send(player, new Payload(sound.getId(), category, volume, pitch));
    }

    public static void toPlayers(Iterable<? extends ServerPlayerEntity> players, SoundEvent sound, float volume, float pitch) {
        toPlayers(players, sound, SoundCategory.MASTER, volume, pitch);
    }

    public static void toPlayers(
            Iterable<? extends ServerPlayerEntity> players,
            SoundEvent sound,
            SoundCategory category,
            float volume,
            float pitch) {
        Payload payload = new Payload(sound.getId(), category, volume, pitch);
        for (ServerPlayerEntity player : players) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void inWorld(
            ServerWorld world,
            Vec3d pos,
            SoundEvent sound,
            SoundCategory category,
            float volume,
            float pitch) {
        world.playSound(null, pos.x, pos.y, pos.z, sound, category, volume, pitch);
    }

    public static void atEntity(Entity source, SoundEvent sound, float volume, float pitch) {
        atEntity(source, sound, source.getSoundCategory(), volume, pitch);
    }

    public static void atEntity(Entity source, SoundEvent sound, SoundCategory category, float volume, float pitch) {
        if (source.getWorld() instanceof ServerWorld world) {
            inWorld(world, source.getEyePos(), sound, category, volume, pitch);
        }
    }

    public static void atEntitySchedule(Entity source, SoundEvent sound, float volume, float pitch, int delayTicks) {
        if (!(source.getWorld() instanceof ServerWorld world)) return;

        Vec3d pos = source.getEyePos();
        SoundCategory category = source.getSoundCategory();
        Scheduler.schedule(() -> inWorld(world, pos, sound, category, volume, pitch), delayTicks);
    }

    public static void atEntityFollow(Entity source, SoundEvent sound, float volume, float pitch, int delayTicks) {
        if (!(source.getWorld() instanceof ServerWorld world)) return;

        var server = world.getServer();
        UUID uuid = source.getUuid();

        Scheduler.schedule(() -> {
            for (ServerWorld currentWorld : server.getWorlds()) {
                Entity entity = currentWorld.getEntity(uuid);

                if (entity != null) {
                    atEntity(entity, sound, volume, pitch);
                    return;
                }
            }
        }, delayTicks);
    }

    public record Payload(Identifier sound,
                          SoundCategory category,
                          float volume,
                          float pitch) implements CustomPayload {
        public static final Id<Payload> ID = new Id<>(WatheExtended.id("client_sound"));
        public static final PacketCodec<RegistryByteBuf, Payload> CODEC = PacketCodec.of(Payload::write, Payload::read);

        public Payload(Identifier sound, float volume, float pitch) {
            this(sound, SoundCategory.MASTER, volume, pitch);
        }

        private void write(RegistryByteBuf buf) {
            buf.writeIdentifier(sound);
            buf.writeFloat(volume);
            buf.writeFloat(pitch);

            if (category != SoundCategory.MASTER) buf.writeEnumConstant(category);
        }

        private static Payload read(RegistryByteBuf buf) {
            Identifier sound = buf.readIdentifier();

            float volume = buf.readFloat();
            float pitch = buf.readFloat();

            SoundCategory category = buf.isReadable() ? buf.readEnumConstant(SoundCategory.class) : SoundCategory.MASTER;

            return new Payload(sound, category, volume, pitch);
        }

        @Override
        public Id<Payload> getId() {
            return ID;
        }
    }
}
