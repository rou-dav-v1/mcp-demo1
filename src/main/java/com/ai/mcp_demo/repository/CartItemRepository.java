package com.ai.mcp_demo.repository;

import com.ai.mcp_demo.entity.CartItem;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartItemRepository extends MongoRepository<CartItem, String> {

    CartItem findByProductId(String productName);
    void deleteByProductId(String productId);

}
