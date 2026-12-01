package com.crumbandco.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Single source of truth for the bakery's public business information.
 * Values come from application.yml (prefix "crumb") and are demo
 * placeholders until the real business details are configured.
 */
@ConfigurationProperties(prefix = "crumb")
public record BusinessProperties(
        String businessName,
        String tagline,
        String phoneDisplay,
        String whatsappNumber,
        String email,
        String address,
        String mapQuery,
        String baseUrl,
        String facebookUrl,
        String instagramUrl,
        List<String> hours,
        String deliveryInfo,
        String customCakeInfo
) {
}
