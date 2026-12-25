package cat.rezelyn.watheextended.game.modifiers.haunted;

import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.game.modifiers.WatheExtendedModifiers;
import de.maxhenkel.voicechat.api.Position;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameMode;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import dev.doctor4t.wathe.api.Role;
import net.minecraft.util.Identifier;

public class HauntedVoiceChatPlugin implements VoicechatPlugin
{
    @Override
    public String getPluginId() {
        return WatheExtended.MOD_ID;
    }
private static final Identifier PARANOID_KILLER_ID =
    Identifier.of("noellesroles", "the_insane_damned_paranoid_killer");

private static boolean isParanoidKiller(Role role) {
    return role != null && PARANOID_KILLER_ID.equals(role.identifier());
}
    //Sends spectator voice packets to all (killer) players with the haunted modifier (skipping those that already are the noelles roles "IDPKoDDDaW")
    public void hauntedMicrophoneEvent(MicrophonePacketEvent event)
    {
        VoicechatServerApi api = event.getVoicechat();
        ServerPlayerEntity spectator = ((ServerPlayerEntity) event.getSenderConnection().getPlayer().getPlayer());
        WorldModifierComponent modifier = WorldModifierComponent.KEY.get(spectator.getWorld());
        GameWorldComponent worldComponent = GameWorldComponent.KEY.get(spectator.getWorld());

        if (spectator.interactionManager.getGameMode().equals(GameMode.SPECTATOR)
        && (WatheExtendedServerConfig.hauntedAllowKillersToHaunt || worldComponent.isInnocent(spectator)))
        {
            spectator.getWorld().getPlayers().forEach((p) -> {
                if (modifier.isModifier(p, WatheExtendedModifiers.HAUNTED)
&& !isParanoidKiller(worldComponent.getRole(p))
                    && GameFunctions.isPlayerAliveAndSurvival(p))
                {
                    double distanceModifier = (double) WatheExtendedServerConfig.hauntedVoicesMaxDistanceMultiplier;
                    if (spectator.distanceTo(p) <= api.getVoiceChatDistance() * distanceModifier)
                    {
                        VoicechatConnection con = api.getConnectionOf(p.getUuid());
                        Position position = api.createPosition(p.getX(), p.getY(), p.getZ());

                        api.sendLocationalSoundPacketTo(con, event.getPacket().locationalSoundPacketBuilder()
                                .position(position)
                                .distance((float) (api.getVoiceChatDistance() * distanceModifier))
                                .build());
                    }
                }
            });
        }
    }

    @Override
    public void registerEvents(EventRegistration registration)
    {
        registration.registerEvent(MicrophonePacketEvent.class, this::hauntedMicrophoneEvent);
        VoicechatPlugin.super.registerEvents(registration);
    }
}
