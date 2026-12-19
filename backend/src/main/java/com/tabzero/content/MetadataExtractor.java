package com.tabzero.content;

import com.tabzero.config.FetcherProperties;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URISyntaxException;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Fetches a URL and extracts safe, public metadata (title, description, Open
 * Graph, site name, thumbnail). Treats fetched content as untrusted data: it is
 * parsed, never executed or rendered as trusted UI. Redirects are followed
 * manually and re-validated by {@link SsrfGuard} on every hop.
 */
@Component
public class MetadataExtractor {

    private final FetcherProperties props;
    private final SsrfGuard ssrfGuard;

    public MetadataExtractor(FetcherProperties props, SsrfGuard ssrfGuard) {
        this.props = props;
        this.ssrfGuard = ssrfGuard;
    }

    public ExtractionResult extract(String url) {
        Connection.Response response = fetchFollowingRedirects(url);

        int code = response.statusCode();
        if (code >= 400) {
            boolean retryable = code >= 500 || code == 429;
            throw new ExtractionException(
                    "HTTP_" + code, "Upstream returned HTTP " + code, retryable);
        }

        String contentType = response.contentType();
        String normalizedType = normalizeContentType(contentType);

        if (contentType == null || !contentType.toLowerCase().contains("text/html")) {
            // Not HTML: we cannot parse metadata, but the save still succeeds.
            return new ExtractionResult(
                    ExtractionStatus.PARTIAL, null, null, null, null, normalizedType, null);
        }

        Document doc;
        try {
            doc = response.parse();
        } catch (IOException e) {
            throw ExtractionException.permanent("PARSE_ERROR", "Could not parse HTML");
        }

        String title = firstNonBlank(meta(doc, "og:title"), doc.title());
        String description = firstNonBlank(
                meta(doc, "og:description"), metaName(doc, "description"));
        String siteName = meta(doc, "og:site_name");
        String thumbnail = absImage(doc);
        String ogType = meta(doc, "og:type");
        String resolvedType = StringUtils.hasText(ogType) ? ogType.toUpperCase() : normalizedType;

        boolean haveSomething = StringUtils.hasText(title) || StringUtils.hasText(description);
        ExtractionStatus status = haveSomething ? ExtractionStatus.COMPLETED : ExtractionStatus.PARTIAL;

        return new ExtractionResult(
                status,
                trim(title, 500),
                trim(description, 2000),
                trim(siteName, 200),
                trim(thumbnail, 1000),
                trim(resolvedType, 100),
                null);
    }

    private Connection.Response fetchFollowingRedirects(String startUrl) {
        String current = startUrl;
        int timeoutMs = (int) props.getReadTimeout().toMillis();
        for (int hop = 0; hop <= props.getMaxRedirects(); hop++) {
            URI uri = toUri(current);
            ssrfGuard.assertSafe(uri);
            try {
                Connection.Response response = Jsoup.connect(current)
                        .userAgent(props.getUserAgent())
                        .timeout(timeoutMs)
                        .maxBodySize(props.getMaxBodyBytes())
                        .followRedirects(false)
                        .ignoreHttpErrors(true)
                        .ignoreContentType(true)
                        .execute();

                int code = response.statusCode();
                if (code >= 300 && code < 400) {
                    String location = response.header("Location");
                    if (!StringUtils.hasText(location)) {
                        return response;
                    }
                    current = uri.resolve(location).toString();
                    continue;
                }
                return response;
            } catch (SocketTimeoutException e) {
                throw ExtractionException.transientFailure("TIMEOUT", "Timed out fetching URL");
            } catch (SsrfGuard.BlockedDestinationException e) {
                throw ExtractionException.permanent("BLOCKED", e.getMessage());
            } catch (IOException e) {
                throw ExtractionException.transientFailure("IO_ERROR", "Network error fetching URL");
            }
        }
        throw ExtractionException.permanent("TOO_MANY_REDIRECTS", "Exceeded redirect limit");
    }

    private static URI toUri(String url) {
        try {
            return new URI(url);
        } catch (URISyntaxException e) {
            throw ExtractionException.permanent("BAD_URL", "Malformed URL during fetch");
        }
    }

    private static String meta(Document doc, String property) {
        return doc.select("meta[property=" + property + "]").attr("content");
    }

    private static String metaName(Document doc, String name) {
        return doc.select("meta[name=" + name + "]").attr("content");
    }

    private static String absImage(Document doc) {
        String abs = doc.select("meta[property=og:image]").first() != null
                ? doc.select("meta[property=og:image]").first().absUrl("content")
                : "";
        return StringUtils.hasText(abs) ? abs : null;
    }

    private static String normalizeContentType(String contentType) {
        if (!StringUtils.hasText(contentType)) {
            return null;
        }
        String lower = contentType.toLowerCase();
        if (lower.contains("text/html")) {
            return "WEBPAGE";
        }
        if (lower.contains("application/pdf")) {
            return "PDF";
        }
        if (lower.startsWith("image/")) {
            return "IMAGE";
        }
        if (lower.startsWith("video/")) {
            return "VIDEO";
        }
        int semi = contentType.indexOf(';');
        return semi > 0 ? contentType.substring(0, semi).trim() : contentType.trim();
    }

    private static String firstNonBlank(String a, String b) {
        return StringUtils.hasText(a) ? a : (StringUtils.hasText(b) ? b : null);
    }

    private static String trim(String value, int max) {
        if (value == null) {
            return null;
        }
        String trimmed = value.strip();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.length() > max ? trimmed.substring(0, max) : trimmed;
    }
}
