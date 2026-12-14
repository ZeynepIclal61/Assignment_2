package com.example.product.repository;

import com.example.product.Product;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository with sample products across several categories,
 * including both available and unavailable products.
 */
public class ProductRepository {

    // LinkedHashMap keeps insertion order so listings are predictable.
    private final Map<Integer, Product> products = new LinkedHashMap<>();

    public ProductRepository() {
        add(1, "Wireless Mouse", "Ergonomic 2.4 GHz wireless mouse", 249.90, true, "Electronics", 4.5f);
        add(2, "Mechanical Keyboard", "RGB mechanical keyboard with brown switches", 1299.00, true, "Electronics", 4.7f);
        add(3, "USB-C Monitor", "27-inch QHD monitor with USB-C input", 8499.00, false, "Electronics", 4.3f);
        add(4, "Clean Code", "A handbook of agile software craftsmanship", 650.00, true, "Books", 4.8f);
        add(5, "Designing Data-Intensive Applications", "Reliable, scalable and maintainable systems", 899.50, false, "Books", 4.9f);
        add(6, "Ceramic Coffee Mug", "350 ml handmade ceramic mug", 179.00, true, "Home", 4.2f);
        add(7, "Desk Lamp", "LED desk lamp with adjustable brightness", 549.00, true, "Home", 4.0f);
        add(8, "Leather Wallet", "Slim genuine leather wallet", 399.00, true, "Accessories", 4.4f);
        add(9, "Laptop Backpack", "Water-resistant 15.6-inch laptop backpack", 749.00, false, "Accessories", 4.6f);
    }

    private void add(int id, String name, String description, double price,
                     boolean available, String category, float rating) {
        Product product = Product.newBuilder()
                .setProductId(id)
                .setName(name)
                .setDescription(description)
                .setPrice(price)
                .setAvailable(available)
                .setCategory(category)
                .setRating(rating)
                .build();
        products.put(id, product);
    }

    public Optional<Product> findById(int productId) {
        return Optional.ofNullable(products.get(productId));
    }

    public List<Product> findAll() {
        return Collections.unmodifiableList(List.copyOf(products.values()));
    }

    public List<Product> findAvailable() {
        return products.values().stream()
                .filter(Product::getAvailable)
                .toList();
    }
}
