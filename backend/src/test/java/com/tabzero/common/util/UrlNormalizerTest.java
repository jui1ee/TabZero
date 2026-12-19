package com.tabzero.common.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tabzero.common.error.ApiException;
import com.tabzero.common.util.UrlNormalizer.NormalizedUrl;
import org.junit.jupiter.api.Test;

class UrlNormalizerTest {

    @Test
    void addsHttpsWhenSchemeMissing() {
        NormalizedUrl n = UrlNormalizer.normalize("example.com/path");
        assertThat(n.canonicalUrl()).isEqualTo("https://example.com/path");
        assertThat(n.domain()).isEqualTo("example.com");
    }

    @Test
    void lowercasesHostAndStripsWww() {
        NormalizedUrl n = UrlNormalizer.normalize("https://WWW.Example.COM/Path");
        assertThat(n.canonicalUrl()).isEqualTo("https://example.com/Path");
        assertThat(n.domain()).isEqualTo("example.com");
    }

    @Test
    void removesDefaultPortsAndFragment() {
        assertThat(UrlNormalizer.normalize("https://example.com:443/a#frag").canonicalUrl())
                .isEqualTo("https://example.com/a");
        assertThat(UrlNormalizer.normalize("http://example.com:80/a").canonicalUrl())
                .isEqualTo("http://example.com/a");
    }

    @Test
    void keepsNonDefaultPort() {
        assertThat(UrlNormalizer.normalize("https://example.com:8443/a").canonicalUrl())
                .isEqualTo("https://example.com:8443/a");
    }

    @Test
    void stripsTrackingParametersButKeepsOthers() {
        NormalizedUrl n = UrlNormalizer.normalize(
                "https://example.com/p?utm_source=x&id=42&utm_medium=y&q=hello");
        assertThat(n.canonicalUrl()).isEqualTo("https://example.com/p?id=42&q=hello");
    }

    @Test
    void dropsTrailingSlashOnNonRootPath() {
        assertThat(UrlNormalizer.normalize("https://example.com/a/b/").canonicalUrl())
                .isEqualTo("https://example.com/a/b");
        assertThat(UrlNormalizer.normalize("https://example.com/").canonicalUrl())
                .isEqualTo("https://example.com/");
    }

    @Test
    void equivalentUrlsProduceSameHash() {
        String a = UrlNormalizer.normalize("http://WWW.Example.com:80/p/?utm_source=z#top").urlHash();
        String b = UrlNormalizer.normalize("http://example.com/p").urlHash();
        assertThat(a).isEqualTo(b);
    }

    @Test
    void differentUrlsProduceDifferentHash() {
        String a = UrlNormalizer.normalize("https://example.com/a").urlHash();
        String b = UrlNormalizer.normalize("https://example.com/b").urlHash();
        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void rejectsNonHttpSchemes() {
        assertThatThrownBy(() -> UrlNormalizer.normalize("ftp://example.com/x"))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> UrlNormalizer.normalize("javascript:alert(1)"))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void rejectsBlankAndHostlessUrls() {
        assertThatThrownBy(() -> UrlNormalizer.normalize("   "))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> UrlNormalizer.normalize("https://"))
                .isInstanceOf(ApiException.class);
    }
}
