package gtnhqol.catchup.mixin;

//#if 1.20.1
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.NewOptions;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
//#else
import gtnhqol.catchup.client.NewOptions;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** "Sprint Window" in Controls, between Auto-Jump and Operator Items Tab. */
@Mixin(ControlsScreen.class)
//#if 1.20.1
public abstract class ControlsMixin extends Screen {

    protected ControlsMixin(Component title) {
        super(title);
    }

    // 1.20.1 places these buttons one by one: the new one takes the operator tab's place, which moves down a row
    @WrapOperation(method = "init", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/OptionInstance;createButton(Lnet/minecraft/client/Options;III)Lnet/minecraft/client/gui/components/AbstractWidget;"))
    private AbstractWidget catchup$sprintWindow(OptionInstance<?> option, Options options, int x, int y, int width,
            Operation<AbstractWidget> original) {
        if (!Catchup.settings.sprintWindowOption || option != options.operatorItemsTab()) {
            return original.call(option, options, x, y, width);
        }
        addRenderableWidget(NewOptions.sprintWindow().createButton(options, x, y, width));
        return original.call(option, options, this.width / 2 - 155, y + 24, width);
    }

    @ModifyArg(method = "init", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/Button$Builder;bounds(IIII)Lnet/minecraft/client/gui/components/Button$Builder;",
            ordinal = 2))
    private int catchup$done(int y) {
        return Catchup.settings.sprintWindowOption ? y + 24 : y;
    }
}
//#else
public abstract class ControlsMixin {

    @ModifyArg(method = "addOptions", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall([Lnet/minecraft/client/OptionInstance;)V"))
    private OptionInstance<?>[] catchup$sprintWindow(OptionInstance<?>[] list) {
        return NewOptions.controls(list);
    }
}
//#endif
