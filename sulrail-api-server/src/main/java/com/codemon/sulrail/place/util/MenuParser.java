package com.codemon.sulrail.place.util;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MenuParser {

    private static final Pattern NUM_TOKEN = Pattern.compile("[-+]?(?:\\d[\\d,\\s]{0,12}\\d|\\d)(?:\\s*원|\\s*[₩￦円])?");
    private static final Pattern BARCODE_LIKE = Pattern.compile("\\b\\d{8,13}\\b");
    private static final Pattern QTY_TOKEN = Pattern.compile("\\b\\d{1,3}\\b");

    private static final String[] TOP_ANCHORS = {
            "상품명","상 품 명","품명","메뉴","단가","수량","금액","상품","item","menu"
    };
    private static final String[] BOTTOM_ANCHORS = {
            "합계","총","결제금액","결제 금액","받을금액","영수금액","영수 금액","신용승인","부가세","면세","카드","승인번호","전표"
    };
    private static final String[] NOISE = {
            "사업자","대표자","주소","전화","tel","고객센터","pos","wifi","http","www","승인","승인번호",
            "거래","주문","주문번호","가맹점","매장명","영수증","전표","카카오톡","포인트","배송",
            "테이블","영수","홈페이지","스마트스토어","vat","부가세","면세","공급가","합 계","합계",
            "현금","카드","일시불","카드전표","신용카드","전자서명","영수금액","받을금액"
    };
    private static final String[] DISCOUNT_OR_GIFT = {"할인","증정","서비스","쿠폰","행사"};

    public record MenuCandidate(String name, Optional<Integer> unitPrice) {}

    public List<MenuCandidate> parse(String raw) {
        if (raw == null || raw.isBlank()) return List.of();

        List<String> lines = normalizeAndSplit(raw);
        List<String> block = cutToItemsBlock(lines);

        List<MenuCandidate> candidates = new ArrayList<>();
        for (String line : block) {
            if (isNoise(line)) continue;
            if (BARCODE_LIKE.matcher(line.replace(" ", "")).find()) continue;

            ParsedLine parsed = parseLine(line);
            if (parsed == null) continue;

            String cleanedName = cleanupName(parsed.name);
            if (cleanedName.length() < 2) continue;

            Integer price = parsed.unitPrice;
            if (price != null && price < 100) price = null;

            candidates.add(new MenuCandidate(cleanedName, Optional.ofNullable(price)));
        }

        Map<String, MenuCandidate> uniq = new LinkedHashMap<>();
        for (MenuCandidate c : candidates) {
            String key = normKey(c.name());
            MenuCandidate prev = uniq.get(key);
            if (prev == null || (prev.unitPrice().isEmpty() && c.unitPrice().isPresent())) {
                uniq.put(key, c);
            }
        }
        return new ArrayList<>(uniq.values());
    }

    private List<String> cutToItemsBlock(List<String> lines) {
        int start = 0, end = lines.size();
        for (int i = 0; i < lines.size(); i++) {
            if (containsAny(lines.get(i), TOP_ANCHORS)) { start = i + 1; break; }
        }
        for (int i = start; i < lines.size(); i++) {
            if (containsAny(lines.get(i), BOTTOM_ANCHORS)) { end = i; break; }
        }
        return new ArrayList<>(lines.subList(start, end));
    }

    private ParsedLine parseLine(String line) {
        String l = squeeze(line);
        if (containsAny(l, DISCOUNT_OR_GIFT)) return null;

        List<NumHit> nums = new ArrayList<>();
        Matcher m = NUM_TOKEN.matcher(l);
        while (m.find()) {
            String token = m.group();
            int value = toMoney(token);
            if (value >= 0) nums.add(new NumHit(m.start(), m.end(), value));
        }
        if (nums.isEmpty()) return null;

        NumHit amountHit = nums.get(nums.size() - 1);
        int amount = amountHit.value;

        Integer qty = null;
        Matcher qm = QTY_TOKEN.matcher(l);
        while (qm.find()) {
            try {
                int q = Integer.parseInt(qm.group());
                if (q >= 1 && q <= 20) qty = q;
            } catch (NumberFormatException ignored) {}
        }

        Integer unit = null;
        if (nums.size() >= 2) {
            NumHit left = nums.get(nums.size() - 2);
            if (qty != null && approx(left.value * qty, amount)) {
                unit = left.value;
            }
        }
        if (unit == null && qty != null && qty > 0) {
            if (amount > 0) unit = amount / qty;
        }
        if (unit == null) unit = amount;

        String name = l.substring(0, Math.max(0, amountHit.start)).trim();
        name = stripTailSymbols(name);

        if (name.isBlank()) return null;
        return new ParsedLine(name, unit);
    }

    private static List<String> normalizeAndSplit(String raw) {
        String t = raw.replace('\uFFE6', '￦').replace('\u20A9','￦')
                .replaceAll("[\\t\\r]+", " ")
                .replaceAll("[\\u200B-\\u200F\\u202A-\\u202E]", "") // 제어문자 제거
                .replaceAll("[()\\[\\]{}＊★◆◇●◎■□▶▷◀◁~_^“”\"'`]", " ");
        String[] lines = t.split("\\R+");
        List<String> out = new ArrayList<>();
        for (String s : lines) {
            String k = s.replaceAll("\\s{2,}", " ").trim();
            if (!k.isBlank()) out.add(k);
        }
        return out;
    }

    private static boolean containsAny(String line, String[] keys) {
        String l = line.toLowerCase();
        for (String k : keys) {
            if (l.contains(k.toLowerCase())) return true;
        }
        return false;
    }

    private static boolean isNoise(String line) {
        return containsAny(line, NOISE) || line.length() <= 1 || line.matches("\\d+");
    }

    private static String cleanupName(String s) {
        String t = s.replaceAll("\\b(x\\s*\\d+|\\d+\\s*x)\\b","")
                .replaceAll("\\b\\d+\\s*(g|ml|kg|개|봉|팩|cc|mL)\\b","")
                .replaceAll("\\s{2,}"," ").trim();
        if (t.length() > 60) t = t.substring(0, 60).trim();
        return t;
    }

    private static String stripTailSymbols(String s) {
        return s.replaceAll("[-·:]+$","").replaceAll("\\s+$","").trim();
    }

    private static String squeeze(String s) {
        return s.replaceAll("\\s{2,}"," ").trim();
    }

    private static boolean approx(int a, int b) {
        return Math.abs(a - b) <= Math.max(50, (int)(0.05 * Math.max(a, b)));
    }

    private static int toMoney(String token) {
        String t = token.replaceAll("[^0-9-]", "").replaceAll("\\s+","");
        if (t.isBlank() || t.equals("-")) return -1;
        try {
            int v = Integer.parseInt(t);
            return Math.abs(v);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String normKey(String s) {
        return s.toLowerCase().replaceAll("\\s+","")
                .replaceAll("[^0-9a-z가-힣]","");
    }

    private static class NumHit {
        int start, end, value;
        NumHit(int s, int e, int v){ start=s; end=e; value=v; }
    }
    private static class ParsedLine {
        String name; Integer unitPrice;
        ParsedLine(String n, Integer p){ name=n; unitPrice=p; }
    }

    public static String normalizeKey(String s) {
        if (s == null) return "";
        return s.toLowerCase()
                .replaceAll("\\s+", "")
                .replaceAll("[^0-9a-z가-힣]", "");
    }
}
