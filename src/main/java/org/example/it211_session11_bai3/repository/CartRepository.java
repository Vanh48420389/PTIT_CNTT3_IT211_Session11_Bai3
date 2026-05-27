package org.example.it211_session11_bai3.repository;

import org.example.it211_session11_bai3.model.entity.ShoppingCart;

import java.util.Optional;

public interface CartRepository {
    Optional<ShoppingCart> findByUserId(String userId);
    ShoppingCart save(ShoppingCart cart);
}
