package com.codemon.sulrail.feature.place.util;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MenuParser {
    public record MenuCandidate(String name, Optional<Integer> unitPrice) {
        public MenuCandidate(String name, int unitPrice) { this(name, Optional.of(unitPrice)); }
    }

    private static final String NUM = "(?:\\d{1,3}(?:[,.\\s]\\d{3})+|\\d{3,})"; // 9,500 / 9 500 / 9500
    private static final Pattern PRICE_ANY  = Pattern.compile("(?<!\\d)(" + NUM + ")(?:\\s*(?:원|￦|₩|KRW))?(?!\\d)");
    private static final Pattern PRICE_ONLY = Pattern.compile("^\\s*(?:￦|₩|KRW)?\\s*(" + NUM + ")\\s*(?:원)?\\s*$");
    private static final Pattern PRICE_THEN_QTY_ONLY =
            Pattern.compile("^\\s*(?:￦|₩|KRW)?\\s*(" + NUM + ")\\s+\\d+\\s*$");

    private static final Pattern TABLE_ROW  = Pattern.compile("^\\s*(?:\\d+[).]\\s*)?(.+?)\\s+(" + NUM + ")\\s+(\\d+)\\s+(" + NUM + ")\\s*$");

    private static final int MIN_PRICE = 800;          // 너무 작은 값 컷
    private static final int MAX_PRICE = 1_000_000;

    private static final Pattern TABLE_START = Pattern.compile("(품명|상품명|메뉴|단가\\s*수량|금액)");
    private static final Pattern TABLE_END = Pattern.compile("(영\\s*수\\s*금\\s*액|합\\s*계|총\\s*액|받\\s*을\\s*금\\s*액|받\\s*은\\s*금\\s*액|승\\s*인\\s*금\\s*액)", Pattern.CASE_INSENSITIVE);

    private static final Set<String> SUMMARY = Set.of("과세","세액","면세","포인트","현금","카드","공급가","부가세");

    private static final String[] FOOTER = {"kicc","jtnet","van","고객용","전표","wifi","wi-fi","ssid","pw","id:"};

    private static final Set<String> LABELS = Set.of("금액","승인금액","받을금액","받은금액","영수금액","합계","총액","공급가","세액","부가세","현금","카드","포인트");

    public List<MenuCandidate> parse(String ocrText) {
        if (ocrText == null || ocrText.isBlank()) return List.of();

        List<String> lines = splitAndNormalize(ocrText);
        lines = mergeCodeWithNextPrice(lines);

        boolean inTable = false;
        List<MenuCandidate> out = new ArrayList<>();
        String carryName = null;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) continue;

            if (!inTable && TABLE_START.matcher(line).find()) { inTable = true; continue; }
            if (inTable && (TABLE_END.matcher(line).find() || isSummaryWord(line))) break;

            if (!inTable) continue;
            if (isNoise(line)) continue;

            Matcher tr = TABLE_ROW.matcher(line);
            if (tr.matches()) {
                String nm = cleanName(tr.group(1));
                int unit  = parsePrice(tr.group(2));
                if (valid(nm, unit) && !isLabel(nm)) out.add(new MenuCandidate(nm, unit));
                carryName = null;
                continue;
            }

            Matcher pm = PRICE_ANY.matcher(line);
            boolean found = false;
            int lastEnd = 0;
            while (pm.find()) {
                found = true;
                int price = parsePrice(pm.group(1));
                String name = cleanName(nearestLeftName(line, pm.start()));
                if (valid(name, price) && !isLabel(name)) {
                    out.add(new MenuCandidate(name, price));
                    carryName = null;
                }
                lastEnd = pm.end();
            }
            if (found) {
                String tail = cleanName(nearestRightName(line, lastEnd));
                if (validName(tail) && !isLabel(tail)) carryName = tail;
                continue;
            }

            if (validName(line) && !isLabel(line)) {
                if (i + 1 < lines.size() && PRICE_THEN_QTY_ONLY.matcher(lines.get(i + 1)).matches()) {
                    Matcher m = PRICE_THEN_QTY_ONLY.matcher(lines.get(i + 1));
                    if (m.find()) {
                        int p = parsePrice(m.group(1));
                        if (valid(line, p)) out.add(new MenuCandidate(cleanName(line), p));
                        i += 1;
                        carryName = null;
                        continue;
                    }
                }
                if (i + 1 < lines.size() && isPriceOnly(lines.get(i + 1))) {
                    int p = parsePrice(extractPriceOnly(lines.get(i + 1)));
                    if (valid(line, p)) out.add(new MenuCandidate(cleanName(line), p));
                    i += 1;
                    carryName = null;
                    continue;
                }

                carryName = cleanName(line);
                continue;
            }

            if (carryName != null && PRICE_THEN_QTY_ONLY.matcher(line).matches()) {
                Matcher m = PRICE_THEN_QTY_ONLY.matcher(line);
                if (m.find()) {
                    int p = parsePrice(m.group(1));
                    if (valid(carryName, p)) out.add(new MenuCandidate(carryName, p));
                    carryName = null;
                    continue;
                }
            }

            if (carryName != null && isPriceOnly(line)) {
                int p = parsePrice(extractPriceOnly(line));
                if (valid(carryName, p)) out.add(new MenuCandidate(carryName, p));
                carryName = null;
            }
        }

        LinkedHashMap<String, MenuCandidate> uniq = new LinkedHashMap<>();
        for (MenuCandidate c : out) uniq.putIfAbsent(normalizeKey(c.name()), c);
        return new ArrayList<>(uniq.values());
    }

    private static List<String> splitAndNormalize(String text) {
        text = text.replace('\r','\n');
        String[] arr = text.split("\n");
        List<String> out = new ArrayList<>(arr.length);
        for (String s : arr) out.add(norm(s));
        return out;
    }

    private static String norm(String s) {
        if (s == null) return "";
        String t = s.replace('\u3000',' ')
                .replace('₩','￦')
                .replaceAll("[\\t\\p{Zs}]+", " ")
                .trim();
        StringBuilder sb = new StringBuilder(t.length());
        for (int i = 0; i < t.length(); i++) {
            char ch = t.charAt(i);
            if (ch >= '\uFF10' && ch <= '\uFF19') sb.append((char)('0' + (ch - '\uFF10')));
            else sb.append(ch);
        }
        return sb.toString();
    }

    private static boolean isPriceOnly(String s) { return PRICE_ONLY.matcher(s).matches(); }
    private static String extractPriceOnly(String s) {
        Matcher m = PRICE_ONLY.matcher(s);
        return m.find() ? m.group(1) : s;
    }
    private static boolean isOnlyDigits(String s) { return s.matches("^\\s*\\d{4,}\\s*$"); }

    private static List<String> mergeCodeWithNextPrice(List<String> in) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < in.size(); i++) {
            String cur = in.get(i).trim();
            if (isOnlyDigits(cur)) {
                if (i + 1 < in.size() && isPriceOnly(in.get(i + 1))) {
                    continue;
                }
                continue;
            }
            out.add(cur);
        }
        return out;
    }

    private static boolean isSummaryWord(String line) {
        String t = line.replaceAll("\\s+","");
        if (TABLE_END.matcher(line).find()) return true;
        return SUMMARY.contains(t);
    }

    private static boolean isNoise(String line) {
        String l = line.toLowerCase(Locale.ROOT);
        if (l.matches(".*\\d{4}-\\d{2}-\\d{2}.*") || l.matches(".*\\d{2}:\\d{2}:\\d{2}.*")) return true;
        if (l.matches(".*\\d{2,4}-\\d{2,4}-\\d{2,4}.*")) return true;
        for (String k : FOOTER) if (l.contains(k)) return true;
        return false;
    }

    private static boolean isLabel(String s) {
        String t = s.replaceAll("\\s+","");
        if (LABELS.contains(t)) return true;
        if (t.length() <= 5 && t.replaceAll("[^액]", "").length() >= 2) return true;
        if (t.matches(".*[금근].{0,2}[액역얘].*")) return true;
        return false;
    }

    private static boolean valid(String name, int price) { return validName(name) && validPrice(price); }

    private static boolean validName(String name) {
        if (name == null) return false;
        String n = name.trim();
        if (n.length() < 2) return false;
        if (!n.matches(".*[A-Za-z가-힣].*")) return false;
        if (isLabel(n)) return false;
        return true;
    }

    private static boolean validPrice(int price) { return price >= MIN_PRICE && price <= MAX_PRICE; }

    private static int parsePrice(String s) { return Integer.parseInt(s.replaceAll("[,\\.\\s]", "")); }

    private static String nearestLeftName(String whole, int priceStart) {
        int from = Math.max(0, priceStart - 30);
        String left = whole.substring(from, priceStart);
        String last20 = left.length() > 20 ? left.substring(left.length() - 20) : left;
        Matcher h = Pattern.compile("([가-힣A-Za-z][가-힣A-Za-z0-9 +/()]{1,20})\\s*$").matcher(last20.trim());
        if (h.find()) return h.group(1).trim();
        return cleanName(left);
    }

    private static String nearestRightName(String whole, int fromIdx) {
        int to = Math.min(whole.length(), fromIdx + 30);
        String right = whole.substring(fromIdx, to);
        Matcher h = Pattern.compile("^\\s*([가-힣A-Za-z][가-힣A-Za-z0-9 +/()]{1,20})").matcher(right);
        if (h.find()) return h.group(1).trim();
        return "";
    }

    private static String cleanName(String s) {
        if (s == null) return "";
        String t = s.trim();
        t = t.replaceAll("^\\s*\\d+\\s*[).·:]\\s*", "");
        t = t.replaceAll("(?:x|X|\\*)\\s*\\d+\\s*(?:개|pcs|PCS)?\\s*$", "");
        t = t.replaceAll("\\((?:옵션|추가|세트|할인|이벤트)[^)]*\\)\\s*$", "");
        t = t.replaceAll("\\s*[-·:]+\\s*$", "");
        return t.trim();
    }

    public static String normalizeKey(String name) {
        if (name == null) return "";
        return name.toLowerCase(Locale.ROOT)
                .replaceAll("[\\p{Punct}\\s]", "");
    }
}
