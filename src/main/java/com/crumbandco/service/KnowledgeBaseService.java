package com.crumbandco.service;

import com.crumbandco.config.BusinessProperties;
import com.crumbandco.model.Product;
import com.crumbandco.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Builds the controlled knowledge base that CrumbBot is allowed to use.
 * It is generated from the configured business information and the live
 * product catalogue, so prices and availability always match the menu.
 */
@Service
public class KnowledgeBaseService {

    private final BusinessProperties business;
    private final ProductRepository productRepository;

    public KnowledgeBaseService(BusinessProperties business, ProductRepository productRepository) {
        this.business = business;
        this.productRepository = productRepository;
    }

    public String buildKnowledgeBase() {
        StringBuilder kb = new StringBuilder();
        kb.append("Business name: ").append(business.businessName()).append('\n');
        kb.append("Type: ").append(business.tagline()).append('\n');
        kb.append("Address: ").append(business.address()).append('\n');
        kb.append("Phone: ").append(business.phoneDisplay()).append('\n');
        kb.append("Email: ").append(business.email()).append('\n');
        kb.append("WhatsApp: customers can message the bakery on WhatsApp at ")
                .append(business.phoneDisplay()).append(".\n");
        kb.append("Opening hours:\n");
        business.hours().forEach(line -> kb.append("- ").append(line).append('\n'));
        kb.append("Custom cakes: ").append(business.customCakeInfo()).append('\n');
        kb.append("Delivery: ").append(business.deliveryInfo()).append('\n');
        kb.append("Ordering: this website is a menu catalogue, not an online shop. ")
                .append("To order or ask about an item, customers should message the bakery on WhatsApp ")
                .append("or use the contact form.\n");
        kb.append("\nCurrent menu (name | category | price in BDT | availability | description):\n");

        List<Product> products = productRepository.findAllByOrderBySortOrderAsc();
        for (Product product : products) {
            kb.append("- ").append(product.getName())
                    .append(" | ").append(product.getCategory().getDisplayName())
                    .append(" | ৳").append(product.getPriceTaka())
                    .append(" | ").append(product.getAvailability().getDisplayName())
                    .append(" | ").append(product.getDescription())
                    .append('\n');
        }
        return kb.toString();
    }
}
