package com.codemon.sulrail.place.util;

import com.codemon.sulrail.place.application.OcrPort;
import com.codemon.sulrail.place.domain.OcrFailReason;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.threeten.bp.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class AddressMatcher {

    private final OcrPort ocrPort;

    public record Verification(boolean verified, OcrFailReason reason, String ocrText) {
        public static Verification ok(String text) { return new Verification(true, null, text); }
        public static Verification fail(OcrFailReason r) { return new Verification(false, r, null); }
    }

    private static final int ADDR_threshold = 55;   // 주소 점수 합격선 (기본)
    private static final int ADDR_STRONG = 80; // 주소가 매우 강하게 맞으면 상호 없어도 통과
    private static final double NAME_threshold = 0.55; // 상호 유사도 합격선 (0~1)

    public Verification verify(MultipartFile receipt,
                               String placeName,
                               String streetAddr,
                               String lotAddr,
                               Duration timeout) {

        if (receipt == null || receipt.isEmpty()) {
            return Verification.fail(OcrFailReason.NO_RECEIPT);
        }

        try {
            OcrPort.Result res = ocrPort.extractText(
                    receipt.getBytes(),
                    receipt.getContentType(),
                    timeout
            );

            if (res instanceof OcrPort.Success s) {
                String text = s.text();
                boolean ok = match(placeName, streetAddr, lotAddr, text);
                return ok ? Verification.ok(text) : Verification.fail(OcrFailReason.MISMATCH);
            }
            if (res instanceof OcrPort.Failure f) {
                return Verification.fail(f.reason() != null ? f.reason() : OcrFailReason.OCR_ERROR);
            }
            return Verification.fail(OcrFailReason.OCR_ERROR);
        } catch (Exception e) {
            return Verification.fail(OcrFailReason.OCR_ERROR);
        }
    }

    private boolean match(String placeName, String streetAddr, String lotAddr, String ocrText) {
        if (ocrText == null || ocrText.isBlank()) return false;

        String tNorm = normalize(ocrText);
        int streetScore = addressScore(streetAddr, tNorm);
        int lotScore = addressScore(lotAddr, tNorm);
        int addrScore = Math.max(streetScore, lotScore);

        List<String> nameCandidates = extractMerchantNames(ocrText);
        double bestNameSim = bestNameSimilarity(placeName, nameCandidates);
        boolean brandOk = brandAliasMatch(placeName, nameCandidates);

        return (addrScore >= ADDR_threshold && (bestNameSim >= NAME_threshold || brandOk))
                || (addrScore >= ADDR_STRONG);
    }

    private int addressScore(String addr, String ocrNorm) {
        if (addr == null || addr.isBlank()) return 0;

        String aNorm = normalize(addr);

        int score = 0;
        if (containsAny(ocrNorm, new String[]{"시","군","구"})) score += 20;
        if (containsAny(ocrNorm, new String[]{"동","읍","면"})) score += 15;
        if (containsAny(ocrNorm, new String[]{"로","길"})) score += 15;

        for (String tok : pickAddrTokens(aNorm)) {
            if (tok.length() > 1 && ocrNorm.contains(tok)) score += 10;
        }

        String digits = aNorm.replaceAll("[^0-9]", "");
        if (digits.length() >= 2 && ocrNorm.contains(digits)) score += 20;

        String shortLoc = aNorm.replaceAll("[0-9]", "");
        if (shortLoc.length() >= 3) {
            String head = shortLoc.substring(0, Math.min(shortLoc.length(), 5));
            if (ocrNorm.contains(head)) score += 10;
        }

        return Math.min(score, 100);
    }

    private static String[] pickAddrTokens(String normalizedAddr) {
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

    private static final Pattern NAME_HINT =
            Pattern.compile("(상호|가맹점|가맹점명|매장명|상호명|MERCHANT|STORE|SHOP)[:\\s]*([\\p{L}0-9 .\\-_/()]+)");

    private List<String> extractMerchantNames(String ocrText) {
        List<String> out = new ArrayList<>();
        String[] lines = ocrText.split("\\R+");

        for (String line : lines) {
            Matcher m = NAME_HINT.matcher(line);
            if (m.find()) {
                String cand = cleanupName(m.group(2));
                if (!cand.isBlank()) out.add(cand);
            }
        }

        for (int i = 0; i < Math.min(lines.length, 10); i++) {
            String l = cleanupName(lines[i]);
            if (l.isBlank()) continue;
            if (isNoise(l)) continue;
            // 문자 비율이 높고 숫자/기호 위주가 아니면 후보로
            String onlyLetters = l.replaceAll("[^\\p{L}]", "");
            if (onlyLetters.length() >= Math.min(3, l.length())) {
                out.add(l);
            }
        }

        LinkedHashSet<String> dedup = new LinkedHashSet<>(out);
        return new ArrayList<>(dedup);
    }

    private String cleanupName(String s) {
        if (s == null) return "";
        String t = s.trim();

        t = t.replaceAll("(?i)\\b(주식회사|유한회사|유한|회사)\\b", "");
        t = t.replaceAll("[㈜\\(\\)\\[\\]]", "");
        t = t.replaceAll("\\b지점\\b|\\b점\\b|\\b영수증\\b|\\b고객센터\\b", "");
        t = t.replaceAll("\\s{2,}", " ").trim();

        if (t.length() > 40) t = t.substring(0, 40).trim();
        return t;
    }

    private boolean isNoise(String line) {
        String l = line.toLowerCase();
        String[] noise = {
                "영수증","고객센터","사업자","대표자","주소","합계","총","부가세","면세","결제","승인","카드","현금","pos",
                "www","http","vat","잔돈","포인트","거스름돈","영수 금액"
        };
        for (String k : noise) {
            if (l.contains(k)) return true;
        }
        if (l.matches(".*\\d{2,4}-\\d{2,4}-\\d{2,4}.*")) return true;
        if (l.matches(".*\\d{4}-\\d{2}-\\d{2}.*") || l.matches(".*\\d{2}:\\d{2}:\\d{2}.*")) return true;
        return false;
    }

    private double bestNameSimilarity(String placeName, List<String> candidates) {
        if (placeName == null || placeName.isBlank() || candidates.isEmpty()) return 0.0;
        String p = normalize(removeBranchSuffix(placeName));
        double best = 0.0;
        for (String c : candidates) {
            double sim = diceBigrams(p, normalize(removeBranchSuffix(c)));
            if (sim > best) best = sim;
        }
        return best;
    }

    private String removeBranchSuffix(String s) {
        return s.replaceAll("(\\s*[\\p{L}0-9]+\\s*)?점$", "")  // ○○점
                .replaceAll("지점$", "")
                .trim();
    }

    // 간단한 bigram Dice 유사도 (0~1)
    private double diceBigrams(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        Set<String> A = bigrams(a);
        Set<String> B = bigrams(b);
        if (A.isEmpty() || B.isEmpty()) return 0.0;
        int inter = 0;
        for (String x : A) if (B.contains(x)) inter++;
        return (2.0 * inter) / (A.size() + B.size());
    }
    private Set<String> bigrams(String s) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (int i = 0; i < s.length() - 1; i++) {
            set.add(s.substring(i, i + 2));
        }
        return set;
    }

    private boolean brandAliasMatch(String placeName, List<String> candidates) {
        if (placeName == null) return false;
        String p = normalize(placeName);
        Map<String, String[]> aliases = new HashMap<>();
        aliases.put("세븐일레븐", new String[]{"7eleven","7-eleven","7 eleven","세븐일레븐"});
        aliases.put("스타벅스", new String[]{"starbucks","스타벅스"});
        aliases.put("던킨", new String[]{"dunkin","던킨","던킨도너츠"});
        aliases.put("이디야", new String[]{"ediya","이디야"});
        aliases.put("파리바게뜨", new String[]{"parisbaguette","파리바게뜨"});

        for (Map.Entry<String, String[]> e : aliases.entrySet()) {
            String brandKey = normalize(e.getKey());
            if (!p.contains(brandKey)) continue;
            for (String alias : e.getValue()) {
                String a = normalize(alias);
                for (String cand : candidates) {
                    if (normalize(cand).contains(a)) return true;
                }
            }
        }
        return false;
    }

    private static String normalize(String s) {
        if (s == null) return "";
        return s.toLowerCase()
                .replaceAll("\\s+", "")
                .replaceAll("[^0-9a-z가-힣]", "");
    }

    private static boolean containsAny(String text, String[] toks) {
        if (toks == null) return false;
        for (String t : toks) {
            if (t != null && t.length() > 0 && text.contains(t)) return true;
        }
        return false;
    }
}
