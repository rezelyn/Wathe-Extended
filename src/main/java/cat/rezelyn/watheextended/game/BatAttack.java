package cat.rezelyn.watheextended.game;

import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.api.SoundPlayer;
import dev.doctor4t.wathe.cca.PlayerPsychoComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.index.WatheSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Util;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class BatAttack {

    private static final Map<UUID, Long> nextHit = new HashMap<>();

    private BatAttack() {
    }

    public record Payload(int target) implements CustomPayload {
        public static final Id<Payload> ID = new Id<>(WatheExtended.id("bat_hit"));
        public static final PacketCodec<RegistryByteBuf, Payload> CODEC = PacketCodec.tuple(PacketCodecs.VAR_INT, Payload::target, Payload::new);

        @Override
        public Id<Payload> getId() {
            return ID;
        }
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(Payload.ID, Payload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Payload.ID, (payload, context) -> hit(context.player(), payload.target()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> nextHit.clear());

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player.isSpectator() || !(entity instanceof PlayerEntity) || !player.getMainHandStack().isOf(WatheItems.BAT)) {
                return ActionResult.PASS;
            }

            player.resetLastAttackedTicks();
            return ActionResult.FAIL;
        });
    }

    private static void hit(ServerPlayerEntity attacker, int targetId) {
        if (!(attacker.getServerWorld().getEntityById(targetId) instanceof ServerPlayerEntity target)) return;
        if (!MeleeHit.isValid(attacker, target, WatheItems.BAT)) return;
        if (!attacker.isCreative() && PlayerPsychoComponent.KEY.get(attacker).getPsychoTicks() <= 0) return;
        if (!tryUseCharge(attacker)) return;

        GameFunctions.killPlayer(target, true, attacker, GameConstants.DeathReasons.BAT);
        SoundPlayer.atEntity(target, WatheSounds.ITEM_BAT_HIT, SoundCategory.PLAYERS, 3f, 1f);
    }

    private static boolean tryUseCharge(ServerPlayerEntity attacker) {
        long now = Util.getMeasuringTimeMs();
        long expected = nextHit.getOrDefault(attacker.getUuid(), now);
        if (now < expected - MeleeHit.COOLDOWN) return false;

        long chargeTime = (long) (attacker.getAttackCooldownProgressPerTick() * 50L);
        nextHit.put(attacker.getUuid(), Math.max(now, expected) + chargeTime);
        return true;
    }
}
