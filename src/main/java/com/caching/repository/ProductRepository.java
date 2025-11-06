package com.caching.repository;

import com.caching.entity.Product;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProductRepository {

    private static final Map<Long, Product> DB = new ConcurrentHashMap<>();
    private static final AtomicLong ID_SEQ = new AtomicLong(0);

    public Product save(Product product) {
        if (product.getId() == null) {
            long id = ID_SEQ.incrementAndGet();
            product.setId(id);
        }
        DB.put(product.getId(), product);
        return product;
    }

    public Product findById(Long id) {
        return DB.get(id);
    }

    public Collection<Product> findAll() {
        return DB.values();
    }

    public void deleteById(Long id) {
        DB.remove(id);
    }

    public boolean existsById(Long id) {
        return DB.containsKey(id);
    }
}