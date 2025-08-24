package com.ai.mcp_demo.tools;

import com.ai.mcp_demo.entity.CartItem;
import com.ai.mcp_demo.repository.CartItemRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ShoppingCartMcpService {

    private CartItemRepository cartItemRepository;

    public ShoppingCartMcpService(CartItemRepository cartItemRepository) {
        this.cartItemRepository = cartItemRepository;
    }

    //tools
    //catlog service
    private static final Map<String, Double> PRODUCTS = Map.of(
            "IPhone", 89999.00,
            "MacBookPro", 149999.00,
            "JBL HeadPhones", 29999.00
    );

    @Tool(name = "addToCart",
            description = "Add a product to the shopping cart. If the product already exist, it updates the quantity.")
    public String addToCart(@ToolParam String productName, @ToolParam int quantity) {

        if (!PRODUCTS.containsKey(productName)) {
            return "product not found";
        }

        Double price = PRODUCTS.get(productName);

        CartItem cartItem = cartItemRepository.findByProductId(productName);

        if (cartItem == null) {
            cartItem = new CartItem();
            cartItem.setProductId(productName);
            cartItem.setProductName(productName);
            cartItem.setQuantity(quantity);
        } else {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        }
        cartItem.setPrice(cartItem.getPrice() * price);

        cartItemRepository.save(cartItem);
        return quantity + " " + productName + " add to cart. Total price: " + (cartItem.getPrice());
    }

    @Tool(name = "removeCart",
            description = "Remove product from the shopping cart.")
    public String removeCart(@ToolParam String productName) {
        cartItemRepository.deleteByProductId(productName);
        return productName + " remove from the cart!";
    }

    @Tool(name = "getCarts",
            description = "Retrieve the current shopping cart.")
    public List<CartItem> getCarts() {
        return cartItemRepository.findAll();
    }

    @Tool(name = "getCartTotalPrice",
            description = "Calculate the total price of the item in the shopping cart.")
    public double getCartTotalPrice() {
        return cartItemRepository.findAll().stream()
                .mapToDouble(CartItem::getPrice).sum();
    }
}
