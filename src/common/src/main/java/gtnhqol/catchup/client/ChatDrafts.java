package gtnhqol.catchup.client;

/** The unsent chat line kept until the game closes, and how a chat screen takes it back. */
public final class ChatDrafts {

    /** What the chat mixin adds to every chat screen. */
    public interface Screen {
        /** The line is finished with (sent, or moved to another screen): nothing to keep when this one goes. */
        void catchup$done();

        /** The screen is closing by itself, so an Esc pressed just before doesn't count against the line. */
        void catchup$closedForPlayer();

        void catchup$restore(String text);

        boolean catchup$isDraft();
    }

    private static String text;

    private ChatDrafts() {
    }

    public static void save(String line) {
        text = line;
    }

    public static void discard() {
        text = null;
    }

    /**
     * Puts the kept line into a chat screen that a key has just opened with {@code prefix}: the chat key ("") takes
     * any line, the command key ("/") only a command.
     */
    public static void restore(Object screen, String prefix) {
        if (text == null || !(screen instanceof Screen chat)) return;
        if (prefix.isEmpty() || text.startsWith(prefix)) chat.catchup$restore(text);
    }
}
