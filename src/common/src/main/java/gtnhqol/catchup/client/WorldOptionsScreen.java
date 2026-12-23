package gtnhqol.catchup.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.LockIconButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
//#if 1.20.1
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.OptionsScreen;
//#else
import net.minecraft.client.gui.screens.options.OptionsScreen;
//#endif
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundLockDifficultyPacket;
import net.minecraft.world.Difficulty;

/** 26.1's World Options screen: the difficulty and its lock, and Edit Game Rules, in a world the player hosts. */
public final class WorldOptionsScreen extends Screen {

    private final Screen parent;
    private CycleButton<Difficulty> difficulty;
    private LockIconButton lock;

    public WorldOptionsScreen(Screen parent) {
        super(Component.translatable("catchup.worldOptions.title"));
        this.parent = parent;
    }

    /** True for the host of the world being played who may use commands. */
    public static boolean allowed() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null && minecraft.hasSingleplayerServer() && minecraft.player != null
                && minecraft.player.hasPermissions(2);
    }

    @Override
    protected void init() {
        HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
        layout.addToHeader(new StringWidget(title, font));

        GridLayout grid = new GridLayout().columnSpacing(8).rowSpacing(4);
        GridLayout pair = new GridLayout();
        boolean hardcore = minecraft.level.getLevelData().isHardcore();
        difficulty = OptionsScreen.createDifficultyButton(0, 0, "options.difficulty", minecraft);
        pair.addChild(difficulty, 0, 0);
        lock = null;
        if (!hardcore) {
            lock = new LockIconButton(0, 0, button -> askToLock());
            difficulty.setWidth(difficulty.getWidth() - lock.getWidth());
            lock.setLocked(minecraft.level.getLevelData().isDifficultyLocked());
            lock.active = !lock.isLocked();
            difficulty.active = !lock.isLocked();
            pair.addChild(lock, 0, 1);
        } else {
            difficulty.active = false;
        }
        grid.addChild(pair, 0, 0);

        Button rules = Button.builder(Component.translatable("catchup.gameRules.button"), button -> openRules())
                .build();
        if (hardcore) {
            rules.active = false;
            rules.setTooltip(Tooltip.create(Component.translatable("catchup.gameRules.disabled.hardcore")));
        }
        grid.addChild(rules, 0, 1);
        layout.addToContents(grid);

        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());
        layout.arrangeElements();
        layout.visitWidgets(this::addRenderableWidget);
    }

    private void openRules() {
        IntegratedServer server = minecraft.getSingleplayerServer();
        if (server != null) minecraft.setScreen(new InGameRulesScreen(this, server));
    }

    private void askToLock() {
        minecraft.setScreen(new ConfirmScreen(yes -> {
            minecraft.setScreen(this);
            if (yes && minecraft.level != null && lock != null) {
                minecraft.getConnection().send(new ServerboundLockDifficultyPacket(true));
                lock.setLocked(true);
                lock.active = false;
                difficulty.active = false;
            }
        }, Component.translatable("difficulty.lock.title"), Component.translatable("difficulty.lock.question",
                minecraft.level.getLevelData().getDifficulty().getDisplayName())));
    }

    @Override
    public void tick() {
        if (!allowed()) minecraft.setScreen(parent);
    }

    //#if 1.20.1
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    //#endif
    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
