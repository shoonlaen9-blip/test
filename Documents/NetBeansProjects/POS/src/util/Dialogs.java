package util;

import javax.swing.JOptionPane;

/**
 * Thin wrapper around {@link JOptionPane} so controllers share one place for
 * user prompts instead of repeating {@code JOptionPane.showXxx(null, ...)}.
 */
public final class Dialogs {

    private Dialogs() {
    }

    public static void message(String message) {
        JOptionPane.showMessageDialog(null, message);
    }

    public static String input(String message) {
        return JOptionPane.showInputDialog(message);
    }

    public static int confirm(String message) {
        return JOptionPane.showConfirmDialog(null, message);
    }
}
