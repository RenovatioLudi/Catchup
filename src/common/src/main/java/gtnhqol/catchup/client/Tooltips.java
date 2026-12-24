package gtnhqol.catchup.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Crossbow and firework tooltips as 1.21.5 writes them: equal entries in a row are counted. */
public final class Tooltips {

    private Tooltips() {
    }

    public interface Group<T> {
        void accept(T first, int count);
    }

    /** Calls {@code group} once for each run of equal entries. */
    public static <T> void runs(List<T> entries, BiPredicate<T, T> equal, Group<T> group) {
        int from = 0;
        for (int i = 1; i <= entries.size(); i++) {
            if (i == entries.size() || !equal.test(entries.get(from), entries.get(i))) {
                group.accept(entries.get(from), i - from);
                from = i;
            }
        }
    }

    /** Lines that belong to the line above: indented and gray. */
    public static List<Component> below(List<Component> lines) {
        List<Component> out = new ArrayList<>(lines.size());
        for (Component line : lines) out.add(Component.literal("  ").append(line).withStyle(ChatFormatting.GRAY));
        return out;
    }
}
