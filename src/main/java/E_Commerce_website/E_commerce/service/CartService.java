package E_Commerce_website.E_commerce.service;


import java.util.List;

import E_Commerce_website.E_commerce.model.Cart;


public interface CartService {

	public Cart saveCart(Integer productId, Integer userId);

	public List<Cart> getCartsByUser(Integer userId);
	
	public Integer getCountCart(Integer userId);

	public void updateQuantity(String sy, Integer cid);

}
