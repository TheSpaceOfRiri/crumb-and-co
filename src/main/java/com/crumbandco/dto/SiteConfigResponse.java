package com.crumbandco.dto;

import java.util.List;

/** Public business information the frontend needs (no secrets). */
public record SiteConfigResponse(
        String businessName,
        String tagline,
        String phoneDisplay,
        String whatsappNumber,
        String email,
        String address,
        String mapEmbedUrl,
        String directionsUrl,
        String facebookUrl,
        String instagramUrl,
        List<String> hours
) {
}
