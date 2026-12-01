package com.crumbandco.controller;

import com.crumbandco.config.BusinessProperties;
import com.crumbandco.dto.SiteConfigResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/config")
public class SiteConfigController {

    private final BusinessProperties business;

    public SiteConfigController(BusinessProperties business) {
        this.business = business;
    }

    @GetMapping
    public SiteConfigResponse getConfig() {
        String encodedQuery = URLEncoder.encode(business.mapQuery(), StandardCharsets.UTF_8);
        return new SiteConfigResponse(
                business.businessName(),
                business.tagline(),
                business.phoneDisplay(),
                business.whatsappNumber(),
                business.email(),
                business.address(),
                "https://maps.google.com/maps?q=" + encodedQuery + "&output=embed",
                "https://www.google.com/maps/search/?api=1&query=" + encodedQuery,
                business.facebookUrl(),
                business.instagramUrl(),
                business.hours()
        );
    }
}
