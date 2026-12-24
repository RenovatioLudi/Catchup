package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import java.util.Locale;
//#if >1.20.1
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import org.spongepowered.asm.mixin.Final;
//#endif
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A search box over the two pack lists, as in 1.21.9. */
@Mixin(PackSelectionScreen.class)
public abstract class PackScreenMixin extends Screen {

    @Shadow private TransferableSelectionList availablePackList;
    @Shadow private TransferableSelectionList selectedPackList;
    //#if >1.20.1
    @Shadow @Final private HeaderAndFooterLayout layout;
    @Unique private LinearLayout catchup$header;
    //#endif
    @Unique private EditBox catchup$search;
    @Unique private String catchup$query = "";

    protected PackScreenMixin(Component title) {
        super(title);
    }

    @Shadow private void populateLists() {
        throw new AssertionError();
    }
    //#if >1.20.1

    @ModifyExpressionValue(method = "init", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToHeader(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"))
    private LayoutElement catchup$keepHeader(LayoutElement header) {
        catchup$header = header instanceof LinearLayout linear ? linear : null;
        return header;
    }
    //#endif

    @Inject(method = "init", at = @At("TAIL"))
    private void catchup$addSearch(CallbackInfo ci) {
        catchup$search = null;
        if (!Catchup.settings.packSearch) return;
        Component hint = Component.translatable("catchup.options.search").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
        EditBox box = new EditBox(font, width / 2 - 100, 32, 200, 15, hint);
        box.setHint(hint);
        box.setValue(catchup$query);
        //#if 1.20.1
        ((SelectionListAccessor) availablePackList).catchup$setTop(51);
        ((SelectionListAccessor) selectedPackList).catchup$setTop(51);
        //#else
        if (catchup$header == null) return;
        catchup$header.addChild(box);
        // title, drop hint and the box, with 4 between them
        catchup$header.spacing(4);
        layout.setHeaderHeight(4 + 9 + 4 + 9 + 4 + 15 + 4);
        repositionElements();
        //#endif
        box.setResponder(query -> {
            catchup$query = query;
            populateLists();
        });
        catchup$search = addRenderableWidget(box);
        setInitialFocus(box);
        if (!catchup$query.isEmpty()) populateLists();
    }
    //#if 1.20.1

    @Inject(method = "tick", at = @At("TAIL"))
    private void catchup$blink(CallbackInfo ci) {
        if (catchup$search != null) catchup$search.tick();
    }
    //#endif

    @Inject(method = "populateLists", at = @At("TAIL"))
    private void catchup$filter(CallbackInfo ci) {
        if (catchup$search == null || catchup$query.isBlank()) return;
        String query = catchup$query.toLowerCase(Locale.ROOT);
        for (TransferableSelectionList list : new TransferableSelectionList[] {availablePackList, selectedPackList}) {
            list.children().removeIf(entry -> {
                PackSelectionModel.Entry pack = ((PackEntryAccessor) entry).catchup$pack();
                return !(pack.getId().toLowerCase(Locale.ROOT).contains(query)
                        || pack.getTitle().getString().toLowerCase(Locale.ROOT).contains(query)
                        || pack.getDescription().getString().toLowerCase(Locale.ROOT).contains(query));
            });
            list.setScrollAmount(list.getScrollAmount());
        }
    }
}
