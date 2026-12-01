package cat.rezelyn.watheextended.client.mixin.compat.sodium;

import com.llamalad7.mixinextras.sugar.Local;
import foundry.veil.ext.sodium.ChunkVertexEncoderVertexExtension;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DefaultFluidRenderer.class, remap = false)
public class VeilFluidNormalMixin {
  @Inject(
      method = "writeQuad",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;sodium$getTexV(I)F"))
  private void watheextended$writeFluidNormal(
      CallbackInfo ci,
      @Local(argsOnly = true) ModelQuadView quad,
      @Local ChunkVertexEncoder.Vertex vertex) {
    ((ChunkVertexEncoderVertexExtension) vertex).veil$setNormal(quad.sodium$getFaceNormal());
  }
}
