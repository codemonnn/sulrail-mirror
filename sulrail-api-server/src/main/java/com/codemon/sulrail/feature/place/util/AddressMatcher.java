package com.codemon.sulrail.feature.place.util;

import com.codemon.sulrail.feature.place.application.OcrPort;
import com.codemon.sulrail.feature.place.domain.OcrFailReason;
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

    private static final int ADDR_THRESHOLD = 55;   // 주소 점수 합격선
    private static final int ADDR_STRONG    = 80;   // 강한 주소 일치 (상호 없어도 통과)
    private static final double NAME_THRESHOLD = 0.55; // 상호 유사도 합격선 (0~1)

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

    public record VerifyDebug(
            boolean verified,
            int streetScore,
            int lotScore,
            int addrScore,
            double bestNameSim,
            boolean brandOk,
            List<String> nameCandidates,
            String text
    ) {}

    public VerifyDebug verifyDebug(MultipartFile receipt,
                                   String placeName,
                                   String streetAddr,
                                   String lotAddr,
                                   Duration timeout) {
        try {
            OcrPort.Result res = ocrPort.extractText(
                    receipt.getBytes(),
                    receipt.getContentType(),
                    timeout
            );
            if (res instanceof OcrPort.Success s) {
                String text = s.text();
                String norm = normalize(unifyProvinceAbbrev(text));

                int street = addressScore(streetAddr, norm);
                int lot    = addressScore(lotAddr, norm);
                int addr   = Math.max(street, lot);

                List<String> names = extractMerchantNames(text);
                double sim = bestNameSimilarity(placeName, names);
                boolean brand = brandAliasMatch(placeName, names);

                boolean ok = (addr >= ADDR_THRESHOLD && (sim >= NAME_THRESHOLD || brand))
                        || (addr >= ADDR_STRONG);

                return new VerifyDebug(ok, street, lot, addr, sim, brand, names, text);
            }
        } catch (Exception ignored) {}

        return new VerifyDebug(false, 0, 0, 0, 0.0, false, List.of(), null);
    }

    private boolean match(String placeName, String streetAddr, String lotAddr, String ocrText) {
        if (ocrText == null || ocrText.isBlank()) return false;

        String tNorm = normalize(unifyProvinceAbbrev(ocrText));
        int streetScore = addressScore(streetAddr, tNorm);
        int lotScore    = addressScore(lotAddr,    tNorm);
        int addrScore   = Math.max(streetScore, lotScore);

        List<String> nameCandidates = extractMerchantNames(ocrText);
        double bestNameSim = bestNameSimilarity(placeName, nameCandidates);
        boolean brandOk    = brandAliasMatch(placeName, nameCandidates);

        return (addrScore >= ADDR_THRESHOLD && (bestNameSim >= NAME_THRESHOLD || brandOk))
                || (addrScore >= ADDR_STRONG);
    }

    private int addressScore(String addrRaw, String ocrNorm) {
        if (addrRaw == null || addrRaw.isBlank()) return 0;

        String aNorm = normalize(unifyProvinceAbbrev(addrRaw));

        int score = 0;
        if (containsAny(ocrNorm, new String[]{"시","군","구"})) score += 20;
        if (containsAny(ocrNorm, new String[]{"동","읍","면"})) score += 15;
        if (containsAny(ocrNorm, new String[]{"로","길"}))     score += 15;

        for (String tok : pickAddrTokens(aNorm)) {
            if (tok.length() > 1 && ocrNorm.contains(tok)) score += 10;
        }

        String digits = aNorm.replaceAll("[^0-9]", "");
        if (digits.length() >= 2 && fuzzyContainsDigits(digits, ocrNorm)) score += 20;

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
                int end   = Math.min(normalizedAddr.length(), idx + 6);
                tokens.add(normalizedAddr.substring(start, end));
            }
        }
        String digits = normalizedAddr.replaceAll("[^0-9]", "");
        if (digits.length() >= 2) tokens.add(digits);
        return tokens.toArray(String[]::new);
    }

    private boolean fuzzyContainsDigits(String digits, String ocrNorm) {
        if (digits == null || digits.isBlank()) return false;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0) sb.append("\\D*");
            sb.append(digits.charAt(i));
        }
        return Pattern.compile(sb.toString()).matcher(ocrNorm).find();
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
            if (l.isBlank() || isNoise(l)) continue;
            String letters = l.replaceAll("[^\\p{L}]", "");
            if (letters.length() >= Math.min(3, l.length())) out.add(l);
        }

        return new ArrayList<>(new LinkedHashSet<>(out));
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
        for (String k : noise) if (l.contains(k)) return true;
        if (l.matches(".*\\d{2,4}-\\d{2,4}-\\d{2,4}.*")) return true; // 전화번호
        if (l.matches(".*\\d{4}-\\d{2}-\\d{2}.*") || l.matches(".*\\d{2}:\\d{2}:\\d{2}.*")) return true; // 날짜/시간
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
        return s.replaceAll("(\\s*[\\p{L}0-9]+\\s*)?점$", "") // ○○점
                .replaceAll("지점$", "")
                .trim();
    }

    private double diceBigrams(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        Set<String> A = bigrams(a), B = bigrams(b);
        if (A.isEmpty() || B.isEmpty()) return 0.0;
        int inter = 0;
        for (String x : A) if (B.contains(x)) inter++;
        return (2.0 * inter) / (A.size() + B.size());
    }
    private Set<String> bigrams(String s) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (int i = 0; i < s.length() - 1; i++) set.add(s.substring(i, i + 2));
        return set;
    }

    private boolean brandAliasMatch(String placeName, List<String> candidates) {
        if (placeName == null) return false;
        String p = normalize(placeName);
        Map<String, String[]> aliases = new HashMap<>();
        aliases.put("세븐일레븐", new String[]{"7eleven","7-eleven","7 eleven","세븐일레븐"});
        aliases.put("스타벅스",   new String[]{"starbucks","스타벅스"});
        aliases.put("던킨",       new String[]{"dunkin","던킨","던킨도너츠"});
        aliases.put("이디야",     new String[]{"ediya","이디야"});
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

    private static String unifyProvinceAbbrev(String s) {
        if (s == null) return "";
        return s.replace("경상북도", "경북")
                .replace("경상남도", "경남")
                .replace("전라북도", "전북")
                .replace("전라남도", "전남")
                .replace("충청북도", "충북")
                .replace("충청남도", "충남")
                .replace("강원특별자치도", "강원")
                .replace("제주특별자치도", "제주")
                .replace("서울특별시", "서울")
                .replace("부산광역시", "부산")
                .replace("대구광역시", "대구")
                .replace("인천광역시", "인천")
                .replace("광주광역시", "광주")
                .replace("대전광역시", "대전")
                .replace("울산광역시", "울산")
                .replace("세종특별자치시", "세종");
    }

    private static boolean containsAny(String text, String[] toks) {
        if (toks == null) return false;
        for (String t : toks) if (t != null && !t.isEmpty() && text.contains(t)) return true;
        return false;
    }
}
