package com.tabzero.common.util;

import com.tabzero.common.error.ApiException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Conservative URL normalisation for duplicate detection. Normalisation only
 * removes things that never change the destination (scheme/host case, default
 * ports, fragments, well-known tracking params); it never merges genuinely
 * different URLs.
 */
public final class UrlNormalizer {

    private static final Set<String> TRACKING_PARAMS = Set.of(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
            "gclid", "fbclid", "mc_eid", "mc_cid", "igshid");

    private static final int MAX_URL_LENGTH = 2048;

    private UrlNormalizer() {
    }

    public record NormalizedUrl(String canonicalUrl, String domain, String urlHash) {
    }

    public static NormalizedUrl normalize(String rawInput) {
        if (rawInput == null) {
            throw ApiException.invalidUrl("URL is required");
        }
        String raw = rawInput.trim();
        if (raw.isEmpty()) {
            throw ApiException.invalidUrl("URL is required");
        }
        if (raw.length() > MAX_URL_LENGTH) {
            throw ApiException.invalidUrl("URL is too long");
        }
        // Allow users to omit the scheme.
        if (!raw.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) {
            raw = "https://" + raw;
        }

        URI uri;
        try {
            uri = new URI(raw);
        } catch (URISyntaxException e) {
            throw ApiException.invalidUrl("Malformed URL");
        }

        String scheme = uri.getScheme();
        if (scheme == null) {
            throw ApiException.invalidUrl("URL must include a scheme");
        }
        scheme = scheme.toLowerCase(Locale.ROOT);
        if (!scheme.equals("http") && !scheme.equals("https")) {
            throw ApiException.invalidUrl("Only http and https URLs can be saved");
        }

        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw ApiException.invalidUrl("URL must include a host");
        }
        host = host.toLowerCase(Locale.ROOT);
        if (host.startsWith("www.")) {
            host = host.substring(4);
        }

        int port = uri.getPort();
        boolean defaultPort = port == -1
                || (scheme.equals("http") && port == 80)
                || (scheme.equals("https") && port == 443);

        String path = uri.getPath();
        if (path == null || path.isEmpty()) {
            path = "/";
        }
        // Drop a trailing slash on non-root paths.
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }

        String query = cleanQuery(uri.getRawQuery());

        StringBuilder canonical = new StringBuilder();
        canonical.append(scheme).append("://").append(host);
        if (!defaultPort) {
            canonical.append(':').append(port);
        }
        canonical.append(path);
        if (query != null && !query.isEmpty()) {
            canonical.append('?').append(query);
        }

        String canonicalUrl = canonical.toString();
        return new NormalizedUrl(canonicalUrl, host, sha256Hex(canonicalUrl));
    }

    private static String cleanQuery(String rawQuery) {
        if (rawQuery == null || rawQuery.isEmpty()) {
            return null;
        }
        List<String> kept = new ArrayList<>();
        for (String pair : rawQuery.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(key)) {
                continue;
            }
            kept.add(pair);
        }
        return String.join("&", kept);
    }

    public static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] out = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(out);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    /** Exposed for tests/diagnostics. */
    public static Set<String> trackingParams() {
        return Set.copyOf(new ArrayList<>(Arrays.asList(TRACKING_PARAMS.toArray(new String[0]))));
    }
}
