package cat.rezelyn.watheextended.client.api;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class SpectatorClient {

    private SpectatorClient() {
    }

    public static boolean isHidden(Entity entity) {
        PlayerEntity viewer = MinecraftClient.getInstance().player;
        return viewer != null && entity != viewer && entity instanceof PlayerEntity && viewer.isSpectator() && entity.isSpectator();
    }
}
