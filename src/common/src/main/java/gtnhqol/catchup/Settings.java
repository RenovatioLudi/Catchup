package gtnhqol.catchup;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * The settings in config/catchup.properties: one switch per feature, plus the values of the options that newer
 * Minecraft keeps in options.txt. The file is read once at start; a value that can't be read falls back to its default.
 */
public final class Settings {

    public boolean f3Screen = true;
    public int f3Scale = -1;
    public boolean repeatKey = true;
    public boolean keyboardInventory = true;
    //#if <=1.21.1
    public boolean gameRules = true;
    public boolean chatDrafts = true;
    public boolean saveChatDrafts = false;
    public boolean sprintWindowOption = true;
    public int sprintWindow = 7;
    public boolean invertMouseXOption = true;
    public boolean invertMouseX = false;
    public boolean repeatLastRecipe = true;
    public boolean cloudsToHorizon = true;
    public int cloudDistance = 128;
    public boolean weatherRadiusOption = true;
    /** 0 until the slider is moved: the game's own radius, which goes by the graphics setting. */
    public int weatherRadius = 0;
    public boolean packSearch = true;
    public boolean musicWhilePaused = true;
    public boolean compactTooltips = true;
    public boolean newerFog = true;
    public boolean improvedFogOption = true;
    public boolean improvedFog = true;
    public boolean nightVisionLight = true;
    public boolean rainSunset = true;
    // the rest change the game's rules: the server's (or the host's) settings count
    public boolean slimeSneak = true;
    public boolean pearlChunks = true;
    public boolean shearsCut = true;
    public boolean leashMobs = true;
    public boolean horseCarrots = true;
    //#endif
    //#if 1.20.1
    public boolean newerMenus = true;
    public int menuBackgroundBlur = 5;
    public boolean lowDiskWarning = true;
    public boolean vehicleNames = true;
    public boolean hideSplashOption = true;
    public boolean hideSplashTexts = false;
    //#endif

    private final Path file;
    private final Consumer<String> warn;

    /** Defaults only, not tied to a file. */
    public Settings() {
        this(null, message -> { });
    }

    private Settings(Path file, Consumer<String> warn) {
        this.file = file;
        this.warn = warn;
    }

    /** Reads {@code file}, or writes it with the defaults when it doesn't exist. */
    public static Settings load(Path file, Consumer<String> warn) {
        Settings s = new Settings(file, warn);
        try {
            if (Files.exists(file)) {
                Properties p = new Properties();
                // decoded leniently: one bad byte should not throw away every setting
                p.load(new StringReader(new String(Files.readAllBytes(file), StandardCharsets.UTF_8)));
                s.apply(p);
            } else {
                write(file, s.describe());
            }
        } catch (IOException | IllegalArgumentException e) {
            warn.accept("Could not read " + file + ", using the defaults: " + e);
        }
        return s;
    }

    private void apply(Properties p) {
        f3Screen = bool(p, "f3Screen", f3Screen);
        f3Scale = number(p, "f3Scale", f3Scale, -1, 16);
        repeatKey = bool(p, "repeatKey", repeatKey);
        keyboardInventory = bool(p, "keyboardInventory", keyboardInventory);
        //#if <=1.21.1
        gameRules = bool(p, "gameRules", gameRules);
        chatDrafts = bool(p, "chatDrafts", chatDrafts);
        saveChatDrafts = bool(p, "saveChatDrafts", saveChatDrafts);
        sprintWindowOption = bool(p, "sprintWindowOption", sprintWindowOption);
        sprintWindow = number(p, "sprintWindow", sprintWindow, 0, 10);
        invertMouseXOption = bool(p, "invertMouseXOption", invertMouseXOption);
        invertMouseX = bool(p, "invertMouseX", invertMouseX);
        repeatLastRecipe = bool(p, "repeatLastRecipe", repeatLastRecipe);
        cloudsToHorizon = bool(p, "cloudsToHorizon", cloudsToHorizon);
        cloudDistance = number(p, "cloudDistance", cloudDistance, 2, 128);
        weatherRadiusOption = bool(p, "weatherRadiusOption", weatherRadiusOption);
        weatherRadius = number(p, "weatherRadius", weatherRadius, 0, 10);
        packSearch = bool(p, "packSearch", packSearch);
        musicWhilePaused = bool(p, "musicWhilePaused", musicWhilePaused);
        compactTooltips = bool(p, "compactTooltips", compactTooltips);
        newerFog = bool(p, "newerFog", newerFog);
        improvedFogOption = bool(p, "improvedFogOption", improvedFogOption);
        improvedFog = bool(p, "improvedFog", improvedFog);
        nightVisionLight = bool(p, "nightVisionLight", nightVisionLight);
        rainSunset = bool(p, "rainSunset", rainSunset);
        slimeSneak = bool(p, "slimeSneak", slimeSneak);
        pearlChunks = bool(p, "pearlChunks", pearlChunks);
        shearsCut = bool(p, "shearsCut", shearsCut);
        leashMobs = bool(p, "leashMobs", leashMobs);
        horseCarrots = bool(p, "horseCarrots", horseCarrots);
        //#endif
        //#if 1.20.1
        newerMenus = bool(p, "newerMenus", newerMenus);
        menuBackgroundBlur = number(p, "menuBackgroundBlur", menuBackgroundBlur, 0, 10);
        lowDiskWarning = bool(p, "lowDiskWarning", lowDiskWarning);
        vehicleNames = bool(p, "vehicleNames", vehicleNames);
        hideSplashOption = bool(p, "hideSplashOption", hideSplashOption);
        hideSplashTexts = bool(p, "hideSplashTexts", hideSplashTexts);
        //#endif
    }

    private static boolean bool(Properties p, String key, boolean fallback) {
        String value = p.getProperty(key);
        if (value == null) return fallback;
        value = value.trim();
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        return fallback;
    }

    private static int number(Properties p, String key, int fallback, int min, int max) {
        String value = p.getProperty(key);
        if (value == null) return fallback;
        try {
            return (int) Math.max(min, Math.min(max, Long.parseLong(value.trim())));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Sets one value from one of the game's own screens and saves it. */
    public void set(String key, Object value) {
        change(Map.of(key, String.valueOf(value)));
    }

    /** Every setting as text, in the file's order. */
    public Map<String, String> values() {
        Map<String, String> values = new LinkedHashMap<>();
        for (String line : describe()) {
            if (line.isEmpty() || line.startsWith("#")) continue;
            int equals = line.indexOf('=');
            values.put(line.substring(0, equals), line.substring(equals + 1));
        }
        return values;
    }

    /**
     * Takes new text for some settings and writes the ones that changed to the file. A number out of range is brought
     * into it, and text that can't be read changes nothing.
     */
    public void change(Map<String, String> changes) {
        Map<String, String> before = values();
        Properties p = new Properties();
        p.putAll(changes);
        apply(p);
        Map<String, String> changed = values();
        changed.entrySet().removeIf(entry -> entry.getValue().equals(before.get(entry.getKey())));
        if (!changed.isEmpty()) save(changed);
    }

    /** Writes some settings back, leaving the rest of the file as the player had it. */
    private void save(Map<String, String> changed) {
        if (file == null) return;
        try {
            List<String> lines = new ArrayList<>();
            if (Files.exists(file)) {
                new String(Files.readAllBytes(file), StandardCharsets.UTF_8).lines().forEach(lines::add);
            } else {
                lines = describe();
            }
            for (Map.Entry<String, String> setting : changed.entrySet()) {
                String key = setting.getKey();
                Pattern line = Pattern.compile("^\\s*" + key + "(\\s*[=:].*|\\s+.*|\\s*)$");
                boolean found = false;
                for (int i = 0; i < lines.size(); i++) {
                    if (line.matcher(lines.get(i)).matches()) {
                        lines.set(i, key + "=" + setting.getValue());
                        found = true;
                    }
                }
                if (!found) lines.add(key + "=" + setting.getValue());
            }
            write(file, lines);
        } catch (IOException e) {
            warn.accept("Could not save " + file + ": " + e);
        }
    }

    private List<String> describe() {
        List<String> lines = new ArrayList<>(List.of(
                "# Catchup. Read when the game starts. Each feature has its own switch.",
                "",
                "# The F3 screen as titled panels, as in 26.4.",
                "f3Screen=" + f3Screen,
                "# Size of the F3 text: -1 as your GUI scale, 0 half the largest that fits, 1-16 that size. Never",
                "# larger than your GUI scale. From 26.3 the game has its own setting, which applies instead.",
                "f3Scale=" + f3Scale,
                "",
                "# The \"Repeat Recipe/Trade\" key under Controls (R).",
                "repeatKey=" + repeatKey,
                "",
                "# Arrow keys and Tab move between slots in containers, Space and Enter click them.",
                "keyboardInventory=" + keyboardInventory));
        //#if <=1.21.1
        lines.addAll(List.of(
                "",
                "# World Options in the options screen, with Edit Game Rules, in a world you host.",
                "gameRules=" + gameRules,
                "",
                "# A half-typed chat message comes back when the chat was closed for you.",
                "chatDrafts=" + chatDrafts,
                "# \"Save Unsent Chats\" under Chat Settings: also keep it when you close the chat yourself.",
                "saveChatDrafts=" + saveChatDrafts,
                "",
                "# The Sprint Window slider under Controls.",
                "sprintWindowOption=" + sprintWindowOption,
                "# Ticks in which tapping forward twice starts a sprint (0-10, 0 turns it off).",
                "sprintWindow=" + sprintWindow,
                "",
                "# Invert Mouse X under Mouse Settings.",
                "invertMouseXOption=" + invertMouseXOption,
                "invertMouseX=" + invertMouseX,
                "",
                "# Space or Enter in the recipe book places the last recipe you clicked again.",
                "repeatLastRecipe=" + repeatLastRecipe,
                "",
                "# Clouds reach the horizon. Left to Sodium or Embeddium when one is installed.",
                "cloudsToHorizon=" + cloudsToHorizon,
                "# \"Cloud Distance\" under Video Settings, in chunks (2-128).",
                "cloudDistance=" + cloudDistance,
                "",
                "# \"Weather Effect Radius\" under Video Settings (3-10; 0 leaves the game's own).",
                "weatherRadiusOption=" + weatherRadiusOption,
                "weatherRadius=" + weatherRadius,
                "",
                "# A search box on the resource and data pack screens.",
                "packSearch=" + packSearch,
                "",
                "# Music keeps playing while the game is paused.",
                "musicWhilePaused=" + musicWhilePaused,
                "",
                "# Crossbow and firework tooltips count equal entries instead of repeating them.",
                "compactTooltips=" + compactTooltips,
                "",
                "# Light haze with distance, thicker in rain.",
                "newerFog=" + newerFog,
                "",
                "# \"Improved Fog\" under Video Settings: the world's edge fades into the sky behind it.",
                "improvedFogOption=" + improvedFogOption,
                "improvedFog=" + improvedFog,
                "",
                "# Night vision lifts dark places to gray instead of brightening every color.",
                "nightVisionLight=" + nightVisionLight,
                "",
                "# Sunrise and sunset colors dim in rain and thunder.",
                "rainSunset=" + rainSunset,
                "",
                "# The rest change the game's rules. In multiplayer the server needs Catchup, and its file counts.",
                "# Sneaking onto slime takes no fall damage.",
                "slimeSneak=" + slimeSneak,
                "",
                "# Thrown ender pearls keep their chunk loaded and stay yours through a relog.",
                "pearlChunks=" + pearlChunks,
                "",
                "# Shears cut leads and take off saddles, horse armor and llama carpets.",
                "shearsCut=" + shearsCut,
                "",
                "# Sneak-click a mob to tie the mobs you're leading to it; a lead takes them back.",
                "leashMobs=" + leashMobs,
                "",
                "# Horses, donkeys and mules eat carrots.",
                "horseCarrots=" + horseCarrots));
        //#endif
        //#if 1.20.1
        lines.addAll(List.of(
                "",
                "# The menu backgrounds of 1.20.5 and later.",
                "newerMenus=" + newerMenus,
                "# \"Menu Background Blur\" under Accessibility Settings (0-10, 0 is off).",
                "menuBackgroundBlur=" + menuBackgroundBlur,
                "",
                "# A warning when the disk is nearly full.",
                "lowDiskWarning=" + lowDiskWarning,
                "",
                "# Renamed minecarts, boats and other objects show their name when looked at.",
                "vehicleNames=" + vehicleNames,
                "",
                "# \"Hide Splash Texts\" under Accessibility Settings.",
                "hideSplashOption=" + hideSplashOption,
                "hideSplashTexts=" + hideSplashTexts));
        //#endif
        return lines;
    }

    private static void write(Path file, List<String> lines) throws IOException {
        Path folder = file.toAbsolutePath().getParent();
        Files.createDirectories(folder);
        Path temporary = Files.createTempFile(folder, "catchup", ".tmp");
        try {
            Files.write(temporary, String.join("\n", lines).concat("\n").getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
