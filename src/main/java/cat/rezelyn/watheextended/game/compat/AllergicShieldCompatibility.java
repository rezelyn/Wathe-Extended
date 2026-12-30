package cat.rezelyn.watheextended.game.compat;

import cat.rezelyn.watheextended.api.SoundPlayer;
import dev.doctor4t.wathe.api.event.AllowPlayerDeath;
import dev.doctor4t.wathe.cca.PlayerPoisonComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import org.aussiebox.starexpress.cca.AllergicComponent;

public final class AllergicShieldCompatibility {

    private AllergicShieldCompatibility() {
    }

    public static void register() {
        AllowPlayerDeath.EVENT.register(AllergicShieldCompatibility::allowDeath);
    }

    private static boolean allowDeath(PlayerEntity victim, PlayerEntity killer, Identifier deathReason) {
        AllergicComponent allergic = AllergicComponent.KEY.get(victim);
        if (!allergic.isAllergic() || allergic.armor <= 0) return true;

        PlayerPoisonComponent poison = PlayerPoisonComponent.KEY.get(victim);
        if (!victim.getUuid().equals(poison.poisoner) || GameConstants.DeathReasons.POISON.equals(deathReason)) {
            return true;
        }

        SoundPlayer.atEntity(victim, WatheSounds.ITEM_PSYCHO_ARMOUR, SoundCategory.MASTER, SoundPlayer.SHIELD_VOLUME, 1f);

        poison.setPoisonTicks(-1, victim.getUuid());
        allergic.armor--;
        allergic.sync();

        return false;
    }
}
