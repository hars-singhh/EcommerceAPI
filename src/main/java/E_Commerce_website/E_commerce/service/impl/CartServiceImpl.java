package E_Commerce_website.E_commerce.service.impl;


import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import E_Commerce_website.E_commerce.model.Cart;
import E_Commerce_website.E_commerce.model.Product;
import E_Commerce_website.E_commerce.model.UserDtls;
import E_Commerce_website.E_commerce.repository.CartRepository;
import E_Commerce_website.E_commerce.repository.ProductRepository;
import E_Commerce_website.E_commerce.repository.UserRepository;
import E_Commerce_website.E_commerce.service.CartService;



@Service
public class CartServiceImpl implements CartService {

	@Autowired
	private CartRepository cartRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ProductRepository productRepository;

	@Override
	public Cart saveCart(Integer productId, Integer userId) {

	    UserDtls userDtls = userRepository.findById(userId)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    // 🚫 Block admin
	    if ("ROLE_ADMIN".equalsIgnoreCase(userDtls.getRole())) {
	        throw new RuntimeException("Admins cannot add items to cart!");
	    }

	    Product product = productRepository.findById(productId)
	            .orElseThrow(() -> new RuntimeException("Product not found"));

	    // 🚫 Block if out of stock
	    if (product.getStock() <= 0) {
	        throw new RuntimeException("Product is out of stock!");
	    }

	    Cart cartStatus = cartRepository.findByProductIdAndUserId(productId, userId);
	    Cart cart;

	    if (ObjectUtils.isEmpty(cartStatus)) {
	        cart = new Cart();
	        cart.setProduct(product);
	        cart.setUser(userDtls);
	        cart.setQuantity(1);
	        cart.setTotalPrice(product.getDiscountPrice());
	    } else {
	        int newQuantity = cartStatus.getQuantity() + 1;

	        if (newQuantity > product.getStock()) {
	            throw new RuntimeException("Not enough stock available!");
	        }

	        cart = cartStatus;
	        cart.setQuantity(newQuantity);
	        cart.setTotalPrice(newQuantity * product.getDiscountPrice());
	    }

	    return cartRepository.save(cart);
	}


	@Override
	public List<Cart> getCartsByUser(Integer userId) {
		List<Cart> carts = cartRepository.findByUserId(userId);

		Double totalOrderPrice = 0.0;
		List<Cart> updateCarts = new ArrayList<>();
		for (Cart c : carts) {
			Double totalPrice = (c.getProduct().getDiscountPrice() * c.getQuantity());
			c.setTotalPrice(totalPrice);
			totalOrderPrice = totalOrderPrice + totalPrice;
			c.setTotalOrderPrice(totalOrderPrice);
			updateCarts.add(c);
		}

		return updateCarts;
	}

	@Override
	public Integer getCountCart(Integer userId) {
		Integer countByUserId = cartRepository.countByUserId(userId);
		return countByUserId;
	}

	@Override
	public void updateQuantity(String sy, Integer cid) {
	    Cart cart = cartRepository.findById(cid)
	            .orElseThrow(() -> new RuntimeException("Cart not found"));

	    Product product = cart.getProduct();
	    int updateQuantity;

	    if ("de".equalsIgnoreCase(sy)) {
	        updateQuantity = cart.getQuantity() - 1;

	        if (updateQuantity <= 0) {
	            cartRepository.delete(cart); // remove item if qty goes 0
	        } else {
	            cart.setQuantity(updateQuantity);
	            cart.setTotalPrice(updateQuantity * product.getDiscountPrice());
	            cartRepository.save(cart);
	        }

	    } else { // increment
	        updateQuantity = cart.getQuantity() + 1;

	        // 🚫 prevent exceeding stock
	        if (updateQuantity > product.getStock()) {
	            throw new RuntimeException("Not enough stock available!");
	        }

	        cart.setQuantity(updateQuantity);
	        cart.setTotalPrice(updateQuantity * product.getDiscountPrice());
	        cartRepository.save(cart);
	    }
	}


}
