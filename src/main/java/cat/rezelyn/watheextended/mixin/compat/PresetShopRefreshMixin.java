package cat.rezelyn.watheextended.mixin.compat;

import cat.rezelyn.orelib.api.network.ServerConfigSchema;
import cat.rezelyn.orelib.api.network.ServerPresetProvider;
import cat.rezelyn.orelib.api.session.CommitOutcome;
import cat.rezelyn.watheextended.network.config.ConfigSchema;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "cat.rezelyn.orelib.api.network.ServerPresetService", remap = false)
public abstract class PresetShopRefreshMixin {

    @Shadow
    @Final
    private ServerPresetProvider<?> provider;

    @WrapOperation(method = "load", require = 0, at = @At(
            value = "INVOKE",
            target = "Lcat/rezelyn/orelib/api/network/ServerConfigSchema;apply(Ljava/lang/Object;Ljava/lang/String;Lcom/google/gson/JsonElement;Lcom/google/gson/JsonElement;Ljava/lang/Runnable;)Lcat/rezelyn/orelib/api/session/CommitOutcome;")
    )

    private CommitOutcome watheextended$applyPresetEntry(ServerConfigSchema<?> schema,
                                                         Object player,
                                                         String key,
                                                         JsonElement expected,
                                                         JsonElement desired,
                                                         Runnable beforeWrite,
                                                         Operation<CommitOutcome> original) {
        return ConfigSchema.applyPresetEntry(provider, () -> original.call(schema, player, key, expected, desired, beforeWrite));
    }
}
