package inventoryextended.mixin.gui;

import inventoryextended.InventoryExtendedConfig;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@SuppressWarnings({"overwrite", "MissingJavadoc"})
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenHeight {

	@Shadow
	protected int inventoryLabelY;

	@ModifyConstant(method = "*", constant = @Constant(intValue = 166), require = 1)
	private static int backgroundHeightExtender(int backgroundHeight) {
		return backgroundHeight + InventoryExtendedConfig.extraPixels();
	}

	@ModifyArg(
			method = "extractLabels",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V",
					ordinal = 1  // 0 = title, 1 = player inventory title
			),
			index = 3  // 0=font, 1=text, 2=x, 3=y, 4=color, 5=shadow
	)
	private int adjustInventoryLabelY(int originalY) {
		return originalY - InventoryExtendedConfig.extraPixels();
	}
}