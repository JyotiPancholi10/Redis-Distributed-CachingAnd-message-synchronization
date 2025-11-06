package com.caching.service;

import com.caching.entity.Product;
import com.caching.publisher.CacheMessagePublisher;
import com.caching.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CacheMessagePublisher publisher;

    // Create product -> save and publish invalidation so other instances clear caches
    @CachePut(value = "products", key = "#result.id")
    public Product createProduct(Product product) {
        Product saved = productRepository.save(product);
        // notify other instances to invalidate 'products' cache (or specific key if you prefer)
        publisher.publish("invalidate:products");
        return saved;
    }

    // Get product (cache-aside via @Cacheable)
    @Cacheable(value = "products", key = "#id")
    public Product getProduct(Long id) {
        System.out.println("Fetching from repository (not cache) for id: " + id);
        return productRepository.findById(id);
    }

    // Update product -> replace in repo, update cache and publish invalidation
    @CachePut(value = "products", key = "#product.id")
    public Product updateProduct(Product product) {
        // if no id provided, treat as create
        if (product.getId() == null) {
            return createProduct(product);
        }
        Product updated = productRepository.save(product);
        publisher.publish("invalidate:products");
        return updated;
    }

    // Delete product -> evict from cache and publish invalidation
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
        publisher.publish("invalidate:products");
    }
}

