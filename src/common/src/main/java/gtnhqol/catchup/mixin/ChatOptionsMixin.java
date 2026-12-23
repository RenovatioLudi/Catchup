package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.NewOptions;
import net.minecraft.client.OptionInstance;
//#if 1.20.1
import net.minecraft.client.gui.screens.ChatOptionsScreen;
import net.minecraft.client.gui.screens.SimpleOptionsSubScreen;
//#else
import net.minecraft.client.gui.screens.options.ChatOptionsScreen;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** "Save Unsent Chats" at the end of Chat Settings. */
//#if 1.20.1
@Mixin(SimpleOptionsSubScreen.class)
//#else
@Mixin(ChatOptionsScreen.class)
//#endif
public abstract class ChatOptionsMixin {

    //#if 1.20.1
    @ModifyArg(method = "init", at = @At(value = "INVOKE",
    //#else
    @ModifyArg(method = "addOptions", at = @At(value = "INVOKE",
    //#endif
            target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall([Lnet/minecraft/client/OptionInstance;)V"))
    private OptionInstance<?>[] catchup$drafts(OptionInstance<?>[] list) {
        //#if 1.20.1
        if (!((Object) this instanceof ChatOptionsScreen)) return list;
        //#endif
        return NewOptions.chat(list);
    }
}
