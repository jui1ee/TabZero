package com.tabzero.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Refresh-token cookie attributes bound from {@code tabzero.security.cookie.*}. */
@ConfigurationProperties(prefix = "tabzero.security.cookie")
public class CookieProperties {

    /** Set Secure attribute (true in any HTTPS environment). */
    private boolean secure = false;

    /** SameSite policy: Lax (same-origin dev proxy), Strict, or None (cross-site HTTPS). */
    private String sameSite = "Lax";

    /** Optional cookie domain; null/blank leaves it host-only. */
    private String domain;

    public boolean isSecure() {
        return secure;
    }

    public void setSecure(boolean secure) {
        this.secure = secure;
    }

    public String getSameSite() {
        return sameSite;
    }

    public void setSameSite(String sameSite) {
        this.sameSite = sameSite;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }
}
