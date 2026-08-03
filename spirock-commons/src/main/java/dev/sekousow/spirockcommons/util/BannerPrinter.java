package dev.sekousow.spirockcommons.util;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public final class BannerPrinter {

    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String CYAN   = "\u001B[36m";
    private static final String BLUE   = "\u001B[34m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GREEN  = "\u001B[32m";
    private static final String DIM    = "\u001B[2m";

    private static final String ASCII_ART = """
             ███████╗██████╗ ██╗██████╗  ██████╗  ██████╗██╗  ██╗
             ██╔════╝██╔══██╗██║██╔══██╗██╔═══██╗██╔════╝██║ ██╔╝
             ███████╗██████╔╝██║██████╔╝██║   ██║██║     █████╔╝
             ╚════██║██╔═══╝ ██║██╔══██╗██║   ██║██║     ██╔═██╗
             ███████║██║     ██║██║  ██║╚██████╔╝╚██████╗██║  ██╗
             ╚══════╝╚═╝     ╚═╝╚═╝  ╚═╝ ╚═════╝  ╚═════╝╚═╝  ╚═╝
            """;

    private BannerPrinter() {}

    public static void printBanner(String version) {
        System.out.println();
        System.out.println(CYAN + BOLD + ASCII_ART + RESET);
        System.out.println(BLUE + BOLD + "  ⚡ API Performance Testing Tool" + RESET);
        System.out.println(DIM + "  Version " + version + " | Built with Quarkus + Java 21" + RESET);
        System.out.println(YELLOW + "  ──────────────────────────────────────────────────────────" + RESET);
        System.out.println();
    }

    public static void printSuccess(String message) {
        System.out.println(GREEN + BOLD + "  ✔ " + RESET + message);
    }

    public static void printError(String message) {
        System.err.println("\u001B[31m" + BOLD + "  ✖ ERROR: " + RESET + message);
    }

    public static void printWarning(String message) {
        System.out.println(YELLOW + BOLD + "  ⚠ " + RESET + message);
    }

    public static void printInfo(String message) {
        System.out.println(CYAN + "  ℹ " + RESET + message);
    }

    public static void printStep(String step, String detail) {
        System.out.println(BLUE + "  → " + BOLD + step + RESET + " " + DIM + detail + RESET);
    }

    public static void printSeparator() {
        System.out.println(DIM + "  ──────────────────────────────────────────────────────────" + RESET);
    }

    public static void printProgressBar(int current, int total, String label) {
        int barWidth = 40;
        int filled = total > 0 ? (int) ((double) current / total * barWidth) : 0;
        String bar = "█".repeat(filled) + "░".repeat(barWidth - filled);
        int percent = total > 0 ? (int) ((double) current / total * 100) : 0;
        System.out.printf("\r  %s [%s%s%s] %d%%  %s    ",
            CYAN, GREEN, bar, CYAN, percent, RESET + label);
        System.out.flush();
    }
}
