package cat.rezelyn.watheextended.game.modifiers.haunted;

import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.AssignedModifier;
import cat.rezelyn.watheextended.game.modifiers.WatheExtendedModifiers;
import de.maxhenkel.voicechat.api.Position;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameMode;

public class HauntedVoiceChatPlugin implements VoicechatPlugin {

    private static final Identifier PARANOID_KILLER_ID =
            Identifier.of("noellesroles", "the_insane_damned_paranoid_killer");

    private static boolean isParanoidKiller(Role role) {
        return role != null && role.identifier().equals(PARANOID_KILLER_ID);
    }

    @Override
    public String getPluginId() {
        return WatheExtended.MOD_ID;
    }

    //Sends spectator voice packets to all (killer) players with the haunted modifier (skipping those that already are the noelle's roles "IDPKoDDDaW").
    public void hauntedMicrophoneEvent(MicrophonePacketEvent event) {
        VoicechatConnection sender = event.getSenderConnection();
        if (sender == null || !(sender.getPlayer().getPlayer() instanceof ServerPlayerEntity spectator)) return;
        if (spectator.interactionManager.getGameMode() != GameMode.SPECTATOR) return;

        GameWorldComponent worldComponent = GameWorldComponent.KEY.get(spectator.getWorld());
        if (!WatheExtendedServerConfig.HAUNTED_ALLOW_KILLERS_TO_HAUNT.serverValue() && !worldComponent.isInnocent(spectator)) return;

        VoicechatServerApi api = event.getVoicechat();
        double maxDistance = api.getVoiceChatDistance() * (double) WatheExtendedServerConfig.HAUNTED_VOICES_MAX_DISTANCE_MULTIPLIER.serverValue();

        spectator.getWorld().getPlayers().forEach(player -> {
            if (!AssignedModifier.hasModifier(player, WatheExtendedModifiers.HAUNTED)
                    || isParanoidKiller(worldComponent.getRole(player))
                    || !GameFunctions.isPlayerAliveAndSurvival(player)
                    || spectator.distanceTo(player) > maxDistance) return;

            VoicechatConnection connection = api.getConnectionOf(player.getUuid());
            if (connection == null) return;

            Position position = api.createPosition(player.getX(), player.getY(), player.getZ());
            api.sendLocationalSoundPacketTo(connection, event.getPacket().locationalSoundPacketBuilder()
                    .position(position)
                    .distance((float) maxDistance)
                    .build());
        });
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::hauntedMicrophoneEvent);
    }
}
