package cat.rezelyn.watheextended.compat.sodium;

import com.bawnorton.mixinsquared.api.MixinCanceller;
import net.fabricmc.loader.api.FabricLoader;

import java.util.List;

public final class VeilFluidCompat implements MixinCanceller {

    public static final boolean REQUIRED = hasVersion("veil", "4.5.2") && hasVersion("sodium", "0.8.14-beta.2");

    private static boolean hasVersion(String modId, String version) {
        return FabricLoader.getInstance()
                .getModContainer(modId)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString().split("\\+", 2)[0])
                .filter(version::equals)
                .isPresent();
    }

    @Override
    public boolean shouldCancel(List<String> targets, String mixin) {
        return REQUIRED && mixin.equals("foundry.veil.fabric.mixin.compat.sodium.DefaultFluidRendererMixin");
    }
}
