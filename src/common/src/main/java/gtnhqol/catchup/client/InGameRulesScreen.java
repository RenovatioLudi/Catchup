package gtnhqol.catchup.client;

import gtnhqol.catchup.mixin.SelectionListInvoker;
//#if 1.21.1
import gtnhqol.catchup.mixin.EditGameRulesAccessor;
//#endif
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameRules;

/**
 * The game's Edit Game Rules screen on the running world, with the search box it has in 26.1. It works on a set of
 * rules of its own: Done hands the changed ones to the server.
 */
public final class InGameRulesScreen extends EditGameRulesScreen {

    /** The rules the screen's widgets show and change. */
    private final GameRules shown;
    private final Screen parent;
    private final IntegratedServer server;
    /** The world's values when the screen opened, by rule name. */
    private final Map<String, String> before;
    private boolean built;

    private EditBox search;
    private AbstractSelectionList<?> list;
    /** Every row of the list, in order; a category row has no rule. */
    private final List<Row> rows = new ArrayList<>();

    private record Row(AbstractSelectionList.Entry<?> entry, GameRules.Category category, GameRules.Key<?> key) {
    }

    public InGameRulesScreen(Screen parent, IntegratedServer server) {
        this(parent, server, new GameRules(), new InGameRulesScreen[1]);
    }

    // self: the callback has to reach this screen, which does not exist yet when the callback is made
    private InGameRulesScreen(Screen parent, IntegratedServer server, GameRules shown, InGameRulesScreen[] self) {
        super(shown, result -> {
            if (result.isPresent()) {
                self[0].done();
            } else {
                self[0].cancel();
            }
        });
        self[0] = this;
        this.shown = shown;
        this.parent = parent;
        this.server = server;
        this.before = values(server.getGameRules());
    }

    private static Map<String, String> values(GameRules rules) {
        Map<String, String> values = new TreeMap<>();
        GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
            @Override
            public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                values.put(key.getId(), rules.getRule(key).serialize());
            }
        });
        return values;
    }

    @Override
    protected void init() {
        // The list takes "Default: ..." from the values it is built with, so build it with the defaults and put the
        // values to edit in afterwards.
        GameRules edited = built ? shown.copy() : server.getGameRules().copy();
        shown.assignFrom(new GameRules(), null);
        super.init();
        built = true;
        findRows();
        apply(edited);

        search = new EditBox(font, width / 2 - 100, 17, 200, 15, Component.translatable("catchup.gameRules.search"));
        search.setHint(Component.translatable("catchup.gameRules.search"));
        search.setResponder(this::filter);
        addRenderableWidget(search);
        moveContents();
        setInitialFocus(search);
    }

    /** The rows in the order the game's list builds them: categories in their order, each with its rules by name. */
    private void findRows() {
        rows.clear();
        for (GuiEventListener child : children()) {
            if (child instanceof AbstractSelectionList<?> found) list = found;
        }
        Map<GameRules.Category, List<GameRules.Key<?>>> byCategory = new TreeMap<>();
        GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
            @Override
            public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                byCategory.computeIfAbsent(key.getCategory(), category -> new ArrayList<>()).add(key);
            }
        });
        int at = 0;
        List<? extends AbstractSelectionList.Entry<?>> entries = list.children();
        for (Map.Entry<GameRules.Category, List<GameRules.Key<?>>> category : byCategory.entrySet()) {
            category.getValue().sort(Comparator.comparing(GameRules.Key::getId));
            if (at < entries.size()) rows.add(new Row(entries.get(at++), category.getKey(), null));
            for (GameRules.Key<?> key : category.getValue()) {
                if (at < entries.size()) rows.add(new Row(entries.get(at++), category.getKey(), key));
            }
        }
    }

    /** Puts {@code rules} into the list's buttons and boxes, and so into the rules on screen. */
    private void apply(GameRules rules) {
        for (Row row : rows) {
            if (row.key() == null || !(row.entry() instanceof ContainerEventHandler holder)) continue;
            for (GuiEventListener widget : holder.children()) {
                set(row.key(), rules, widget);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends GameRules.Value<T>> void set(GameRules.Key<?> raw, GameRules rules, GuiEventListener widget) {
        GameRules.Key<T> key = (GameRules.Key<T>) raw;
        T value = rules.getRule(key);
        if (widget instanceof EditBox box) {
            box.setValue(value.serialize());
        } else if (widget instanceof CycleButton<?> button && value instanceof GameRules.BooleanValue bool) {
            ((CycleButton<Boolean>) button).setValue(bool.get());
            shown.getRule(key).setFrom(value, null);
        }
    }

    /** Makes room for the search box: title at the top, the box under it, the list below that. */
    private void moveContents() {
        //#if 1.20.1
        list.updateSize(width, height, 36, height - 32);
        //#else
        ((EditGameRulesAccessor) this).catchup$layout().setHeaderHeight(36);
        repositionElements();
        //#endif
    }

    //#if 1.21.1
    @Override
    protected void repositionElements() {
        super.repositionElements();
        for (GuiEventListener child : children()) {
            if (child instanceof StringWidget name) name.setY(4);
        }
        if (search != null) search.setPosition(width / 2 - 100, 17);
    }

    //#endif
    private void filter(String text) {
        String wanted = text.toLowerCase(Locale.ROOT);
        List<AbstractSelectionList.Entry<?>> kept = new ArrayList<>();
        Row heading = null;
        for (Row row : rows) {
            if (row.key() == null) {
                heading = row;
            } else if (matches(row, wanted)) {
                if (heading != null) kept.add(heading.entry());
                heading = null;
                kept.add(row.entry());
            }
        }
        ((SelectionListInvoker) list).catchup$replaceEntries(kept);
        list.setScrollAmount(0);
    }

    private static boolean matches(Row row, String wanted) {
        String name = row.key().getDescriptionId();
        String description = name + ".description";
        return row.key().getId().toLowerCase(Locale.ROOT).contains(wanted)
                || I18n.get(name).toLowerCase(Locale.ROOT).contains(wanted)
                || I18n.get(row.category().getDescriptionId()).toLowerCase(Locale.ROOT).contains(wanted)
                || I18n.exists(description) && I18n.get(description).toLowerCase(Locale.ROOT).contains(wanted);
    }

    private boolean changed() {
        return !values(shown).equals(before);
    }

    /** The Done button. */
    private void done() {
        Map<String, String> now = values(shown);
        GameRules edited = shown.copy();
        server.execute(() -> GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
            @Override
            public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                if (!now.get(key.getId()).equals(before.get(key.getId()))) {
                    server.getGameRules().getRule(key).setFrom(edited.getRule(key), server);
                }
            }
        }));
        minecraft.setScreen(parent);
    }

    /** Cancel and Esc. */
    private void cancel() {
        if (!changed()) {
            minecraft.setScreen(parent);
            return;
        }
        minecraft.setScreen(new ConfirmScreen(discard -> minecraft.setScreen(discard ? parent : this),
                Component.translatable("catchup.gameRules.discard.title"),
                Component.translatable("catchup.gameRules.discard.message")));
    }

    @Override
    public void tick() {
        super.tick();
        if (!WorldOptionsScreen.allowed()) minecraft.setScreen(parent);
    }
}
