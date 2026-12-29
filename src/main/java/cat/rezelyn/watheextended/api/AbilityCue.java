package cat.rezelyn.watheextended.api;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public enum AbilityCue {
    ARSONIST("stupid_express", "arsonist"),
    AVARICIOUS("stupid_express", "avaricious"),
    BELLRINGER("kinswathe", "bellringer"),
    CLEANER("kinswathe", "cleaner"),
    DREAMER("kinswathe", "dreamer"),
    HUNTER("kinswathe", "hunter"),
    ROBOT("kinswathe", "robot"),
    STARSTRUCK("starexpress", "starstruck"),
    THIEF("stupid_express", "thief"),
    VULTURE("noellesroles", "vulture");

    public final Identifier role;

    AbilityCue(String mod, String role) {
        this.role = Identifier.of(mod, role);
    }

    public boolean isPublic() {
        return WatheExtendedServerConfig.abilityCueEnabled(role);
    }

    public void play(PlayerEntity actor, SoundEvent sound, SoundCategory category, float pitch) {
        if (WatheExtendedServerConfig.SUPPRESS_ABILITY_VFX_SFX.serverValue() || !(actor instanceof ServerPlayerEntity player)) return;

        if (isPublic()) {
            SoundPlayer.atEntity(player, sound, category, SoundPlayer.ABILITY_VOLUME, pitch);
        } else {
            SoundPlayer.toPlayer(player, sound, category, SoundPlayer.ABILITY_VOLUME, pitch);
        }
    }
}
