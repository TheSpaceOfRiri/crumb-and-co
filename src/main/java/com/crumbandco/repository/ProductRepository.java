package com.crumbandco.repository;

import com.crumbandco.model.Product;
import com.crumbandco.model.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOrderBySortOrderAsc();

    List<Product> findByCategoryOrderBySortOrderAsc(ProductCategory category);

    List<Product> findByFeaturedTrueOrderBySortOrderAsc();
}
