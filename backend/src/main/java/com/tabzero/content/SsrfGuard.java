package com.tabzero.content;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Defends the URL fetcher against SSRF: only http/https, no internal/private/
 * loopback/link-local destinations, DNS resolved and every resolved address
 * checked. Call {@link #assertSafe(URI)} on the initial URL and on every redirect.
 */
@Component
public class SsrfGuard {

    private static final Logger log = LoggerFactory.getLogger(SsrfGuard.class);

    public static class BlockedDestinationException extends RuntimeException {
        public BlockedDestinationException(String message) {
            super(message);
        }
    }

    public void assertSafe(URI uri) {
        String scheme = uri.getScheme();
        if (scheme == null
                || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            throw new BlockedDestinationException("Only http/https destinations are allowed");
        }
        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new BlockedDestinationException("Missing host");
        }
        String lower = host.toLowerCase(Locale.ROOT);
        if (lower.equals("localhost")
                || lower.endsWith(".localhost")
                || lower.endsWith(".local")
                || lower.endsWith(".internal")) {
            throw new BlockedDestinationException("Internal host not allowed");
        }

        InetAddress[] addresses;
        try {
            addresses = InetAddress.getAllByName(host);
        } catch (UnknownHostException e) {
            throw new BlockedDestinationException("Host could not be resolved");
        }
        for (InetAddress address : addresses) {
            if (isBlocked(address)) {
                log.debug("Blocked SSRF destination host={} resolved={}", host, address);
                throw new BlockedDestinationException("Destination resolves to a disallowed address");
            }
        }
    }

    private boolean isBlocked(InetAddress address) {
        if (address.isLoopbackAddress()
                || address.isAnyLocalAddress()
                || address.isLinkLocalAddress()
                || address.isSiteLocalAddress()
                || address.isMulticastAddress()) {
            return true;
        }
        byte[] bytes = address.getAddress();
        if (bytes.length == 4) {
            int b0 = bytes[0] & 0xFF;
            int b1 = bytes[1] & 0xFF;
            // CGNAT 100.64.0.0/10
            if (b0 == 100 && b1 >= 64 && b1 <= 127) {
                return true;
            }
            // 0.0.0.0/8 "this network"
            if (b0 == 0) {
                return true;
            }
        } else if (bytes.length == 16) {
            // IPv6 unique local addresses fc00::/7
            if ((bytes[0] & 0xFE) == 0xFC) {
                return true;
            }
        }
        return false;
    }
}
