package com.tomberzz.gamble;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/** Parses payment chat lines, recolours them, and decides which to hide. */
public final class ChatFormat {
    public record Payment(boolean received, String name, long amount, String amountText) {}

    private static Pattern recv, sent;
    private static String recvSrc, sentSrc;

    private ChatFormat() {}

    private static Pattern compile(String s) {
        try { return Pattern.compile(s); } catch (Exception e) { return null; }
    }

    public static String strip(String raw) { return raw.replaceAll("\u00A7.", "").trim(); }

    public static Payment parse(String clean) {
        Cfg c = Cfg.I;
        if (recvSrc == null || !recvSrc.equals(c.paidRegex)) { recvSrc = c.paidRegex; recv = compile(recvSrc); }
        if (sentSrc == null || !sentSrc.equals(c.sentRegex)) { sentSrc = c.sentRegex; sent = compile(sentSrc); }
        Payment p = tryParse(recv, clean, true);
        return p != null ? p : tryParse(sent, clean, false);
    }

    private static Payment tryParse(Pattern pat, String clean, boolean received) {
        if (pat == null) return null;
        Matcher m = pat.matcher(clean);
        if (!m.matches() || m.groupCount() < 3) return null;
        try {
            String unit = m.group(3) == null ? "" : m.group(3);
            long amount = Money.parse(m.group(2), unit);
            return new Payment(received, m.group(1), amount, m.group(2) + unit.toUpperCase());
        } catch (Exception e) { return null; }
    }

    public static boolean hidden(Payment p) {
        Cfg c = Cfg.I;
        if (!c.filterEnabled || p == null || p.amount() >= c.filterAmount) return false;
        return p.received() ? c.filterReceived : c.filterSent;
    }

    private static Style style(int argb, boolean bold) {
        return Style.EMPTY.withColor(argb & 0xFFFFFF).withBold(bold);
    }

    public static Component recolor(Payment p) {
        Cfg c = Cfg.I;
        MutableComponent out = Component.literal("");
        Style grey = style(0xFFCCCCCC, false);
        if (p.received()) {
            out.append(Component.literal(p.name()).withStyle(style(c.nameColor, c.nameBold)));
            out.append(Component.literal(" paid you ").withStyle(grey));
            out.append(Component.literal("+$" + p.amountText()).withStyle(style(c.receivedColor, c.amountBold)));
        } else {
            out.append(Component.literal("You paid ").withStyle(grey));
            out.append(Component.literal(p.name()).withStyle(style(c.nameColor, c.nameBold)));
            out.append(Component.literal(" -$" + p.amountText()).withStyle(style(c.sentColor, c.amountBold)));
            if (c.showTaxText && c.taxPercent > 0) {
                long tax = Math.round(p.amount() * c.taxPercent / 100.0);
                out.append(Component.literal("  (tax $" + Money.format(tax) + ")")
                        .withStyle(c.colorTax ? style(c.taxColor, false) : grey));
            }
        }
        return out;
    }
}
