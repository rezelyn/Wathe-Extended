package cat.rezelyn.watheextended.component;

import cat.rezelyn.watheextended.WatheExtended;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

import java.util.UUID;

public final class ForbiddenLoversRound implements AutoSyncedComponent {

    public static final ComponentKey<ForbiddenLoversRound> KEY =
            ComponentRegistry.getOrCreate(WatheExtended.id("forbidden_lovers_round"), ForbiddenLoversRound.class);

    private UUID first;
    private UUID second;
    private Boolean won;

    public void assign(UUID first, UUID second) {
        this.first = first;
        this.second = second;
        won = null;
    }

    public boolean hasPair() {
        return first != null && second != null;
    }

    public boolean contains(UUID player) {
        return player.equals(first) || player.equals(second);
    }

    public void clear(World world) {
        if (hasPair()) {
            assign(null, null);
            KEY.sync(world);
        }
    }

    public void finish(World world, boolean won) {
        this.won = won;
        KEY.sync(world);
    }

    public Boolean resultFor(UUID player) {
        if (won == null) {
            return null;
        }
        if (contains(player)) {
            return won;
        }

        return won ? Boolean.FALSE : null;
    }

    @Override
    public boolean shouldSyncWith(ServerPlayerEntity player) {
        return !hasPair() || won != null;
    }

    @Override
    public void readFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registries) {
        first = tag.containsUuid("first") ? tag.getUuid("first") : null;
        second = tag.containsUuid("second") ? tag.getUuid("second") : null;
        won = tag.contains("won") ? Boolean.valueOf(tag.getBoolean("won")) : null;
    }

    @Override
    public void writeToNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registries) {
        if (!hasPair()) {
            return;
        }

        tag.putUuid("first", first);
        tag.putUuid("second", second);
        if (won != null) {
            tag.putBoolean("won", won);
        }
    }
}
