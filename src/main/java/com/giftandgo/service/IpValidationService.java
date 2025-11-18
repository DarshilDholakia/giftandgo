package com.giftandgo.service;

import com.giftandgo.exception.IpBlockedException;
import com.giftandgo.model.IpApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Service responsible for validating IP addresses.
 */
@Service
public class IpValidationService {

    private static final Set<String> BLOCKED_COUNTRIES = Set.of("CN", "ES", "US"); // China, Spain, USA
    private static final Set<String> BLOCKED_ASNS = Set.of("AS16509", "AS15169", "AS8075"); // AWS, Google/GCP, Microsoft/Azure

    private final RestClient restClient;

    /**
     * Primary constructor used by Spring.
     */
    @Autowired
    public IpValidationService(RestClient.Builder restClientBuilder,
                               @Value("${ip.api.url:http://ip-api.com/json/}") String ipApiUrl) {
        this(restClientBuilder.baseUrl(ipApiUrl).build());
    }

    /**
     * Secondary constructor exposed for testing (allows injecting a pre-configured RestClient).
     */
    IpValidationService(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Validates an IP address by checking against blocked countries and ISPs.
     *
     * @param ipAddress The IP address to validate
     * @throws IpBlockedException If the IP is from a blocked country or ISP
     */
    public void validateIp(String ipAddress) {
        if (ipAddress == null || ipAddress.trim().isEmpty()) {
            throw new IpBlockedException("IP address is required");
        }

        if (!isPublicIpAddress(ipAddress)) {
            // Skip validation for private IPs (e.g., local testing)
            return;
        }

        try {
            String encodedIp = java.net.URLEncoder.encode(ipAddress, StandardCharsets.UTF_8);
            IpApiResponse response = restClient.get()
                    .uri(encodedIp)
                    .retrieve()
                    .body(IpApiResponse.class);

            if (response == null) {
                throw new IpBlockedException("Unable to validate IP address");
            }

            if ("fail".equals(response.getStatus())) {
                throw new IpBlockedException("IP validation failed: " + response.getMessage());
            }

            // Check blocked countries
            if (response.getCountryCode() != null && 
                BLOCKED_COUNTRIES.contains(response.getCountryCode().toUpperCase())) {
                throw new IpBlockedException(
                    String.format("Access denied: IP address from blocked country (%s)", 
                        response.getCountry())
                );
            }

            // Check blocked ASNs
            String asn = response.getAutonomousSystemNumber();
            if (asn != null) {
                String normalizedAsn = asn.toUpperCase().trim();
                for (String blockedAsn : BLOCKED_ASNS) {
                    if (normalizedAsn.startsWith(blockedAsn)) {
                        throw new IpBlockedException(
                            String.format("Access denied: IP address from blocked ASN (%s)", normalizedAsn)
                        );
                    }
                }
            }

        } catch (IpBlockedException e) {
            throw e;
        } catch (Exception e) {
            throw new IpBlockedException("Error validating IP address: " + e.getMessage(), e);
        }
    }

    /**
     * Gets IP information for logging purposes.
     *
     * @param ipAddress The IP address to query
     * @return IpApiResponse with IP information
     */
    public IpApiResponse getIpInfo(String ipAddress) {
        if (ipAddress == null || ipAddress.trim().isEmpty()) {
            return null;
        }

        if (!isPublicIpAddress(ipAddress)) {
            return null;
        }

        try {
            String encodedIp = java.net.URLEncoder.encode(ipAddress, StandardCharsets.UTF_8);
            return restClient.get()
                    .uri(encodedIp)
                    .retrieve()
                    .body(IpApiResponse.class);
        } catch (Exception e) {
            // Return null if we can't get IP info (for logging purposes, we'll continue)
            return null;
        }
    }

    /**
     * Determines if an IP address is public (i.e., not loopback or private).
     */
    private boolean isPublicIpAddress(String ipAddress) {
        try {
            InetAddress inetAddress = InetAddress.getByName(ipAddress);
            return !(inetAddress.isAnyLocalAddress()
                    || inetAddress.isLoopbackAddress()
                    || inetAddress.isLinkLocalAddress()
                    || inetAddress.isSiteLocalAddress());
        } catch (UnknownHostException e) {
            // If we can't resolve it, treat it as public to ensure validation occurs
            return true;
        }
    }
}

