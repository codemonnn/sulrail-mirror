package com.codemon.sulrail.place.util;

import java.util.ArrayList;
import java.util.List;

public final class OcrTextUtils {
    private OcrTextUtils() {}

    public static String normalize(String s) {
        if (s == null) return "";
        return s.toLowerCase()
                .replaceAll("\\s+", "")
                .replaceAll("[^0-9a-z가-힣]", "");
    }

    public static boolean containsAny(String text, String[] tokens) {
        if (text == null || tokens == null) return false;
        for (String tok : tokens) {
            if (tok != null && tok.length() > 1 && text.contains(tok)) return true;
        }
        return false;
    }

    public static String[] pickAddrTokens(String normalizedAddr) {
        if (normalizedAddr == null) return new String[0];

        List<String> tokens = new ArrayList<>();

        for (String key : new String[]{"로","길","동"}) {
            int idx = normalizedAddr.indexOf(key);
            if (idx >= 0) {
                int start = Math.max(0, idx - 4);
                int end = Math.min(normalizedAddr.length(), idx + 6);
                tokens.add(normalizedAddr.substring(start, end));
            }
        }

        String digits = normalizedAddr.replaceAll("[^0-9]", "");
        if (digits.length() >= 2) tokens.add(digits);

        return tokens.toArray(String[]::new);
    }
}
