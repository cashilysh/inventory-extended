package inventoryextended.mixin.gui;

import inventoryextended.client.DynamicContainerBackground;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class DynamicBackgroundBlitMixin {

    @Inject(
            method = "blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void inventoryextended$extendContainerBackground(
            GuiPipeline pipeline,
            Identifier texture,
            int x,
            int y,
            float u,
            float v,
            int width,
            int height,
            int textureWidth,
            int textureHeight,
            CallbackInfo ci
    ) {
        if (DynamicContainerBackground.tryDrawExtended(
                (GuiGraphicsExtractor) (Object) this,
                pipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight)) {
            ci.cancel();
        }
    }
}
