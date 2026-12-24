package gtnhqol.catchup.client;

import gtnhqol.catchup.mixin.CategoryRuleEntryAccessor;
import gtnhqol.catchup.mixin.EditGameRulesAccessor;
import gtnhqol.catchup.mixin.RuleEntryAccessor;
import gtnhqol.catchup.mixin.SelectionListInvoker;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FormattedCharSequence;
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
    private EditGameRulesScreen.RuleList list;
    /** Every row of the list, in order. */
    private final List<Row> rows = new ArrayList<>();
    /** What is typed in the search box, kept when the screen is built again. */
    private String query = "";

    /**
     * A row of the list. A heading has no id. A rule row has the id its tooltip starts with, and the key of that
     * id when the game knows it.
     */
    private record Row(EditGameRulesScreen.RuleEntry entry, String id, GameRules.Key<?> key) {
        boolean heading() {
            return id == null;
        }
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
        //#if 1.20.1
        // the boxes are made anew; a bad number left in an old one must not keep Done greyed out
        ((EditGameRulesAccessor) (Object) this).catchup$invalid().clear();
        //#endif
        super.init();
        built = true;
        findRows();
        apply(edited);
        // and every rule, also one without a button or box here, holds the world's value again
        shown.assignFrom(edited, null);

        search = new EditBox(font, width / 2 - 100, 17, 200, 15, Component.translatable("catchup.gameRules.search"));
        search.setHint(Component.translatable("catchup.gameRules.search")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        search.setValue(query);
        search.setResponder(this::filter);
        addRenderableWidget(search);
        moveContents();
        if (!query.isEmpty()) filter(query);
        setInitialFocus(search);
    }

    /**
     * The list's rows, each matched to its rule by the id its tooltip starts with: other mods add headings and move
     * rules between them, so the order says nothing.
     */
    private void findRows() {
        rows.clear();
        for (GuiEventListener child : children()) {
            if (child instanceof EditGameRulesScreen.RuleList found) list = found;
        }
        Map<String, GameRules.Key<?>> keys = new HashMap<>();
        GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
            @Override
            public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                keys.put(key.getId(), key);
            }
        });
        for (EditGameRulesScreen.RuleEntry entry : list.children()) {
            List<FormattedCharSequence> tooltip = ((RuleEntryAccessor) entry).catchup$tooltip();
            String id = tooltip == null || tooltip.isEmpty() ? null : text(tooltip.get(0));
            rows.add(new Row(entry, id, id == null ? null : keys.get(id)));
        }
    }

    private static String text(FormattedCharSequence line) {
        StringBuilder out = new StringBuilder();
        line.accept((index, style, codePoint) -> {
            out.appendCodePoint(codePoint);
            return true;
        });
        return out.toString();
    }

    /** Puts {@code rules} into the list's buttons and boxes, and so into the rules on screen. */
    private void apply(GameRules rules) {
        for (Row row : rows) {
            if (row.key() == null) continue;
            for (GuiEventListener widget : row.entry().children()) {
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
        } else if (widget instanceof CycleButton<?> button) {
            if (value instanceof GameRules.BooleanValue bool) ((CycleButton<Boolean>) button).setValue(bool.get());
        } else if (widget instanceof Button button && !(value instanceof GameRules.BooleanValue)
                && !(value instanceof GameRules.IntegerValue)) {
            // another mod's choice of names (Fabric's enum rules): a button that goes to the next one
            GameRules.Value<?> own = shown.getRule(key);
            String before = own.serialize();
            for (int press = 0; press < 100 && !own.serialize().equals(value.serialize()); press++) {
                button.onPress();
                if (own.serialize().equals(before)) break;
            }
        }
    }

    /** Makes room for the search box: title at the top, the box under it, the list below that. */
    private void moveContents() {
        //#if 1.20.1
        list.updateSize(width, height, 36, height - 32);
        //#else
        ((EditGameRulesAccessor) (Object) this).catchup$layout().setHeaderHeight(36);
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
        query = text;
        String wanted = text.toLowerCase(Locale.ROOT);
        List<EditGameRulesScreen.RuleEntry> kept = new ArrayList<>();
        Row heading = null;
        String headingName = "";
        for (Row row : rows) {
            if (row.heading()) {
                heading = row;
                headingName = row.entry() instanceof EditGameRulesScreen.CategoryRuleEntry category
                        ? ((CategoryRuleEntryAccessor) category).catchup$label().getString() : "";
            } else {
                if (wanted.isEmpty() || matches(row, wanted, headingName)) {
                    if (heading != null) kept.add(heading.entry());
                    heading = null;
                    kept.add(row.entry());
                }
            }
        }
        ((SelectionListInvoker) list).catchup$replaceEntries(kept);
        list.setScrollAmount(0);
    }

    private static boolean matches(Row row, String wanted, String category) {
        if (row.id().toLowerCase(Locale.ROOT).contains(wanted)
                || category.toLowerCase(Locale.ROOT).contains(wanted)) {
            return true;
        }
        if (row.key() == null) return false;
        String name = row.key().getDescriptionId();
        String description = name + ".description";
        return I18n.get(name).toLowerCase(Locale.ROOT).contains(wanted)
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
                    T rule = server.getGameRules().getRule(key);
                    rule.setFrom(edited.getRule(key), server);
                    // the message operators get when newer versions change a rule from this screen
                    Component message = Component.translatable("commands.gamerule.set", key.getId(), rule.serialize());
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        if (server.getPlayerList().isOp(player.getGameProfile())) player.sendSystemMessage(message);
                    }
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
