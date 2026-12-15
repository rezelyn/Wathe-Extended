package cat.rezelyn.watheextended.game;

import cat.rezelyn.watheextended.api.MapVariables;
import dev.doctor4t.wathe.index.WatheEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public final class ItemBoundsChecker {

    private ItemBoundsChecker() {
    }

    public static void tick(ServerWorld world) {
        Box playArea = MapVariables.getPlayArea(world);
        if (playArea == null) return;

        var displaced = world.getEntitiesByType(EntityType.ITEM, item -> !playArea.contains(item.getPos()));
        if (displaced.isEmpty()) return;

        List<Entity> targets = new ArrayList<>();
        for (var player : world.getPlayers()) {
            if (playArea.contains(player.getPos()) && player.isAlive() && !player.isSpectator() && !player.isCreative()) {
                targets.add(player);
            }
        }
        targets.addAll(world.getEntitiesByType(WatheEntities.PLAYER_BODY, playArea, body -> playArea.contains(body.getPos())));
        if (targets.isEmpty()) return;

        for (ItemEntity item : displaced) {
            Vec3d destination = findClosest(item.getPos(), targets).getPos();
            item.requestTeleport(destination.x, destination.y, destination.z);
        }
    }

    private static Entity findClosest(Vec3d from, List<Entity> candidates) {
        Entity entity = candidates.getFirst();
        double best = Double.MAX_VALUE;
        for (Entity candidate : candidates) {
            double distance = from.squaredDistanceTo(candidate.getPos());
            if (distance < best) {
                best = distance;
                entity = candidate;
            }
        }
        return entity;
    }
}
