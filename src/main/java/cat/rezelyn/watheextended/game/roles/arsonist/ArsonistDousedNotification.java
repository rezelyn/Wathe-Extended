package cat.rezelyn.watheextended.game.roles.arsonist;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.SoundPlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import pro.fazeclan.river.stupid_express.constants.SERoles;
import pro.fazeclan.river.stupid_express.role.arsonist.cca.DousedPlayerComponent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ArsonistDousedNotification {

    private static final Map<UUID, Long> PENDING = new HashMap<>();
    private static long ticks;

    private ArsonistDousedNotification() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(ArsonistDousedNotification::tick);
    }

    public static void schedule(ServerPlayerEntity player) {
        if (!WatheExtendedServerConfig.ARSONIST_DOUSED_NOTIFICATION_ENABLED.serverValue()) return;
        long delay = (long) WatheExtendedServerConfig.ARSONIST_DOUSED_NOTIFICATION_DELAY.serverValue() * 20L;
        PENDING.put(player.getUuid(), ticks + delay);
    }

    private static void tick(MinecraftServer server) {
        ticks++;
        PENDING.entrySet().removeIf(entry -> {
            if (ticks < entry.getValue()) return false;
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());

            if (WatheExtendedServerConfig.ARSONIST_DOUSED_NOTIFICATION_ENABLED.serverValue()
                    && player != null
                    && DousedPlayerComponent.KEY.get(player).isDoused()) {

                player.sendMessage(Text.translatable("message.watheextended.arsonist.doused").withColor(SERoles.ARSONIST.color()), true);
                SoundPlayer.toPlayer(player, SoundEvents.BLOCK_HONEY_BLOCK_SLIDE, SoundCategory.PLAYERS, SoundPlayer.NOTICE_VOLUME, 1f);
            }
            return true;
        });
    }
}
