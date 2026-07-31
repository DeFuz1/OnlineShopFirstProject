package com.example.reliseru;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;


public class CartManager {
    private static CartManager instance;
    private final List<CartItem> cartItems = new ArrayList<>();

    private CartManager() {}

    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public void addItemToCart(CartItem item) {
        for (CartItem existingItem : cartItems) {
            if (existingItem.getProductId() == item.getProductId()) {
                existingItem.increaseQuantity();
                return;
            }
        }
        cartItems.add(item);
    }

    public void removeItem(int productId) {
        Iterator<CartItem> iterator = cartItems.iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            if (item.getProductId() == productId) {
                iterator.remove();
                return;
            }
        }
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public int getTotalPrice() {
        int total = 0;
        for (CartItem item : cartItems) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }
}
