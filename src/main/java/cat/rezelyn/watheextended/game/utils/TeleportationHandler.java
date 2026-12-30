package cat.rezelyn.watheextended.game.utils;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.MapVariables;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class TeleportationHandler {

    private static final Map<ServerWorld, Long> countdownStarts = new WeakHashMap<>();

    private TeleportationHandler() {
    }

    public static void tick(ServerWorld world, GameWorldComponent.GameStatus status, long worldTime) {
        if (status != GameWorldComponent.GameStatus.STARTING) {
            countdownStarts.remove(world);
            return;
        }
        long start = countdownStarts.computeIfAbsent(world, ignored -> worldTime);
        if (worldTime - start == 40 && WatheExtendedServerConfig.RTP_ENABLED.value(world)) {
            var readyArea = MapVariables.getReadyArea(world);
            if (readyArea != null) {
                teleportPlayers(world, world.getPlayers(player -> readyArea.contains(player.getPos())));
            }
        }
    }

    // RTP
    public static int teleportAll(ServerWorld world) {
        return teleportPlayers(world, world.getPlayers());
    }

    private static int teleportPlayers(ServerWorld world, List<ServerPlayerEntity> players) {
        WatheExtendedWorldComponent component = WatheExtendedWorldComponent.KEY.get(world);

        List<TeleportationSlot> slots = new ArrayList<>(component.getTeleportationSlots().values());
        if (slots.isEmpty()) return 0;

        List<ServerPlayerEntity> eligible = new ArrayList<>(players);
        if (eligible.isEmpty()) return 0;

        Collections.shuffle(eligible);
        Collections.shuffle(slots);

        int count = Math.min(eligible.size(), slots.size());
        for (int id = 0; id < count; id++) {
            ServerPlayerEntity player = eligible.get(id);
            TeleportationSlot slot = slots.get(id);
            TeleportTarget target = new TeleportTarget(world,
                    new Vec3d(slot.x, slot.y, slot.z),
                    Vec3d.ZERO,
                    slot.yaw,
                    slot.pitch,
                    TeleportTarget.NO_OP);

            if (player.hasVehicle()) {
                player.stopRiding();
            }

            player.teleportTo(target);
        }
        return count;
    }
}
