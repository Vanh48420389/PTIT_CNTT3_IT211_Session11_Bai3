package org.example.it211_session11_bai3.repository;

import org.example.it211_session11_bai3.model.entity.Product;
import org.example.it211_session11_bai3.model.entity.ShoppingCart;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(String id);
}

