package com.resolveit.resolveitapp.util;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SensitiveDataMasker {

    private SensitiveDataMasker() {}

    public record Masked(String text, Set<String> found) {}

    private static final Pattern CARD = Pattern.compile("\\b(?:\\d[ -]?){12,18}\\d\\b");
    private static final Pattern AADHAAR = Pattern.compile("\\b\\d{4}[ -]?\\d{4}[ -]?\\d{4}\\b");
    private static final Pattern PAN = Pattern.compile("\\b[A-Z]{5}\\d{4}[A-Z]\\b");
    private static final Pattern SECRET = Pattern.compile("\\b(?:sk-|ghp_|AKIA)[A-Za-z0-9_\\-]{16,}");
    private static final Pattern PASSWORD = Pattern.compile(
            "(?i)\\b(password|passwd|pwd|passcode)\\s*(?:[:=]\\s*(\\S+)|\\bis\\s+((?=\\S*[\\d!@#$%^&*])\\S+))");

    public static Masked mask(String input) {
        if (input == null || input.isBlank()) return new Masked(input, Set.of());
        Set<String> found = new LinkedHashSet<>();

        String s = replace(input, CARD, found, "card number", m -> {
            String d = m.group().replaceAll("\\D", "");
            return luhn(d) ? "•••• " + d.substring(d.length() - 4) : null;
        });
        s = replace(s, AADHAAR, found, "ID number", m -> {
            String d = m.group().replaceAll("\\D", "");
            return "•••• " + d.substring(8);
        });
        s = replace(s, PAN, found, "ID number", m -> "••••" + m.group().substring(6));
        s = replace(s, SECRET, found, "secret key", m -> "•••• (secret removed)");
        s = replace(s, PASSWORD, found, "password", m -> m.group(1) + ": ••••••••");
        return new Masked(s, found);
    }

    public static String warning(Masked... all) {
        Set<String> types = new LinkedHashSet<>();
        for (Masked m : all) types.addAll(m.found());
        return types.isEmpty() ? null
                : "We hid sensitive data (" + String.join(", ", types)
                  + ") before saving. Please do not share it in tickets.";
    }

    private static String replace(String s, Pattern p, Set<String> found, String label,
                                  Function<Matcher, String> fn) {
        Matcher m = p.matcher(s);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String r = fn.apply(m);
            if (r == null) {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group()));
            } else {
                found.add(label);
                m.appendReplacement(sb, Matcher.quoteReplacement(r));
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static boolean luhn(String d) {
        int sum = 0;
        boolean alt = false;
        for (int i = d.length() - 1; i >= 0; i--) {
            int n = d.charAt(i) - '0';
            if (alt) { n *= 2; if (n > 9) n -= 9; }
            sum += n;
            alt = !alt;
        }
        return sum % 10 == 0;
    }
}
