package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.Tooltips;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
//#if 1.20.1
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.FireworkStarItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
//#else
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A rocket's equal stars are counted: "3 x Small Ball". */
//#if 1.20.1
@Mixin(FireworkRocketItem.class)
//#else
@Mixin(Fireworks.class)
//#endif
public abstract class FireworkTooltipMixin {

    //#if 1.20.1
    @Inject(method = "appendHoverText", at = @At("HEAD"), cancellable = true)
    private void catchup$count(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag,
            CallbackInfo ci) {
        CompoundTag fireworks = stack.getTagElement("Fireworks");
        if (!Catchup.settings.compactTooltips || fireworks == null) return;
        if (fireworks.contains("Flight", 99)) {
            lines.add(Component.translatable("item.minecraft.firework_rocket.flight").append(CommonComponents.SPACE)
                    .append(String.valueOf((int) fireworks.getByte("Flight"))).withStyle(ChatFormatting.GRAY));
        }
        ListTag stars = fireworks.getList("Explosions", 10);
        List<CompoundTag> list = new ArrayList<>(stars.size());
        for (int i = 0; i < stars.size(); i++) list.add(stars.getCompound(i));
        Tooltips.runs(list, CompoundTag::equals, (star, count) -> {
            List<Component> own = new ArrayList<>();
            FireworkStarItem.appendHoverText(star, own);
            catchup$group(lines, own, count);
        });
        ci.cancel();
    }
    //#else
    @Shadow @Final private int flightDuration;
    @Shadow @Final private List<FireworkExplosion> explosions;

    @Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
    private void catchup$count(Item.TooltipContext context, Consumer<Component> lines, TooltipFlag flag,
            CallbackInfo ci) {
        if (!Catchup.settings.compactTooltips) return;
        if (flightDuration > 0) {
            lines.accept(Component.translatable("item.minecraft.firework_rocket.flight").append(CommonComponents.SPACE)
                    .append(String.valueOf(flightDuration)).withStyle(ChatFormatting.GRAY));
        }
        List<Component> out = new ArrayList<>();
        Tooltips.runs(explosions, FireworkExplosion::equals, (star, count) -> {
            List<Component> own = new ArrayList<>();
            star.addShapeNameTooltip(own::add);
            star.addAdditionalTooltip(own::add);
            catchup$group(out, own, count);
        });
        out.forEach(lines);
        ci.cancel();
    }
    //#endif

    /** {@code own} is a star's shape line followed by its colours and effects. */
    @org.spongepowered.asm.mixin.Unique
    private static void catchup$group(List<Component> lines, List<Component> own, int count) {
        if (own.isEmpty()) return;
        lines.add(count == 1 ? own.get(0)
                : Component.translatable("catchup.tooltip.stars", count, own.get(0)).withStyle(ChatFormatting.GRAY));
        lines.addAll(Tooltips.below(own.subList(1, own.size())));
    }
}
