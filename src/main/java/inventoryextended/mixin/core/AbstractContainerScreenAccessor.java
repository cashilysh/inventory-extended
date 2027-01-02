package inventoryextended.mixin.core;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {

    @Accessor("imageWidth")
    int getImageWidth();

    @Accessor("imageHeight")
    @Mutable
    void setImageHeight(int imageHeight);

    @Accessor("leftPos")
    int getLeftPos();

    @Accessor("topPos")
    void setTopPos(int topPos);
}
