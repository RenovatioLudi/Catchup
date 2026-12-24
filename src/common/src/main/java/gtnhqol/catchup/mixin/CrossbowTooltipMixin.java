package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.Tooltips;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//#if 1.20.1
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Shadow;
//#else
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ChargedProjectiles;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** "Projectile: 3 x Arrow", with each projectile's own lines below. */
@Mixin(CrossbowItem.class)
public abstract class CrossbowTooltipMixin {

    //#if 1.20.1
    @Shadow private static List<ItemStack> getChargedProjectiles(ItemStack crossbow) {
        throw new AssertionError();
    }
    //#endif

    @Inject(method = "appendHoverText", at = @At("HEAD"), cancellable = true)
    //#if 1.20.1
    private void catchup$count(ItemStack stack, Level context, List<Component> lines, TooltipFlag flag,
            CallbackInfo ci) {
        if (!Catchup.settings.compactTooltips || !CrossbowItem.isCharged(stack)) return;
        List<ItemStack> loaded = getChargedProjectiles(stack);
    //#else
    private void catchup$count(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag,
            CallbackInfo ci) {
        if (!Catchup.settings.compactTooltips) return;
        ChargedProjectiles charged = stack.get(DataComponents.CHARGED_PROJECTILES);
        List<ItemStack> loaded = charged == null ? List.of() : charged.getItems();
    //#endif
        if (loaded.isEmpty()) return;
        Tooltips.runs(loaded, ItemStack::matches, (projectile, count) -> {
            lines.add(count == 1
                    ? Component.translatable("catchup.tooltip.projectile.single", projectile.getDisplayName())
                    : Component.translatable("catchup.tooltip.projectile.multiple", count, projectile.getHoverName()));
            List<Component> own = new ArrayList<>();
            //#if 1.20.1
            projectile.getItem().appendHoverText(projectile, context, own, TooltipFlag.Default.NORMAL);
            //#else
            projectile.getItem().appendHoverText(projectile, context, own, TooltipFlag.NORMAL);
            //#endif
            lines.addAll(Tooltips.below(own));
        });
        ci.cancel();
    }
}
