package dev.drygo.stella.util;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

// Parses message strings — legacy & codes and inline #RRGGBB hex — into Text.
// A color (legacy or hex) resets prior formatting, like vanilla; &r resets everything.
public final class TextUtils {

    private TextUtils() {}

    public static MutableText parse(String input) {
        MutableText result = Text.empty();
        if (input == null || input.isEmpty()) return result;

        Style style = Style.EMPTY;
        StringBuilder buffer = new StringBuilder();

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            // Inline hex: #RRGGBB
            if (c == '#' && hasHex(input, i + 1)) {
                flush(result, buffer, style);
                int rgb = Integer.parseInt(input.substring(i + 1, i + 7), 16);
                style = Style.EMPTY.withColor(TextColor.fromRgb(rgb));
                i += 6;
                continue;
            }

            // Legacy codes: & or §
            if ((c == '&' || c == '§') && i + 1 < input.length()) {
                char code = Character.toLowerCase(input.charAt(i + 1));
                Style next = applyLegacy(style, code);
                if (next != null) {
                    flush(result, buffer, style);
                    style = next;
                    i++;
                    continue;
                }
            }

            buffer.append(c);
        }

        flush(result, buffer, style);
        return result;
    }

    public static Formatting nearestFormatting(int rgb) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        Formatting best = Formatting.WHITE;
        int bestDist = Integer.MAX_VALUE;
        for (Formatting f : Formatting.values()) {
            if (!f.isColor() || f.getColorValue() == null) continue;
            int v = f.getColorValue();
            int dr = r - ((v >> 16) & 0xFF), dg = g - ((v >> 8) & 0xFF), db = b - (v & 0xFF);
            int dist = dr * dr + dg * dg + db * db;
            if (dist < bestDist) {
                bestDist = dist;
                best = f;
            }
        }
        return best;
    }

    public static int parseHex(String hex) {
        if (hex == null || !hex.matches("#[A-Fa-f0-9]{6}")) return -1;
        return Integer.parseInt(hex.substring(1), 16);
    }

    private static void flush(MutableText out, StringBuilder buffer, Style style) {
        if (!buffer.isEmpty()) {
            out.append(Text.literal(buffer.toString()).setStyle(style));
            buffer.setLength(0);
        }
    }

    private static boolean hasHex(String s, int start) {
        if (start + 6 > s.length()) return false;
        for (int i = start; i < start + 6; i++) {
            char c = s.charAt(i);
            boolean hex = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
            if (!hex) return false;
        }
        return true;
    }

    // null = unknown code, so the '&' is kept as a literal.
    private static Style applyLegacy(Style style, char code) {
        return switch (code) {
            case '0' -> color(Formatting.BLACK);
            case '1' -> color(Formatting.DARK_BLUE);
            case '2' -> color(Formatting.DARK_GREEN);
            case '3' -> color(Formatting.DARK_AQUA);
            case '4' -> color(Formatting.DARK_RED);
            case '5' -> color(Formatting.DARK_PURPLE);
            case '6' -> color(Formatting.GOLD);
            case '7' -> color(Formatting.GRAY);
            case '8' -> color(Formatting.DARK_GRAY);
            case '9' -> color(Formatting.BLUE);
            case 'a' -> color(Formatting.GREEN);
            case 'b' -> color(Formatting.AQUA);
            case 'c' -> color(Formatting.RED);
            case 'd' -> color(Formatting.LIGHT_PURPLE);
            case 'e' -> color(Formatting.YELLOW);
            case 'f' -> color(Formatting.WHITE);
            case 'k' -> style.withObfuscated(true);
            case 'l' -> style.withBold(true);
            case 'm' -> style.withStrikethrough(true);
            case 'n' -> style.withUnderline(true);
            case 'o' -> style.withItalic(true);
            case 'r' -> Style.EMPTY;
            default -> null;
        };
    }

    private static Style color(Formatting formatting) {
        // A legacy color code resets other formatting, as in vanilla.
        return Style.EMPTY.withColor(formatting);
    }
}
