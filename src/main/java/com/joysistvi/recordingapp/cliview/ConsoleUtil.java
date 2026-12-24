package com.joysistvi.recordingapp.cliview;

public final class ConsoleUtil {
    private ConsoleUtil() {}

    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
        // IntelliJ's Run window ignores ANSI codes, so add blank lines as a fallback
        for (int i = 0; i < 3; i++) System.out.println();
    }

    public static String truncate(String text, int max) {
        if (text == null) return "-";
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    public static String line(int... widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) sb.append("-".repeat(w + 2)).append("+");
        return sb.toString();
    }
}