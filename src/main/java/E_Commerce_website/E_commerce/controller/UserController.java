package E_Commerce_website.E_commerce.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import E_Commerce_website.E_commerce.model.Cart;
import E_Commerce_website.E_commerce.model.Category;
import E_Commerce_website.E_commerce.model.OrderRequest;
import E_Commerce_website.E_commerce.model.ProductOrder;
import E_Commerce_website.E_commerce.model.UserDtls;
import E_Commerce_website.E_commerce.repository.ProductOrderRepository;
import E_Commerce_website.E_commerce.repository.UserRepository;
import E_Commerce_website.E_commerce.service.CartService;
import E_Commerce_website.E_commerce.service.CategoryService;
import E_Commerce_website.E_commerce.service.OrderService;
import E_Commerce_website.E_commerce.service.ProductService;
import E_Commerce_website.E_commerce.service.UserService;
import E_Commerce_website.E_commerce.util.CommonUtil;
import E_Commerce_website.E_commerce.util.OrderStatus;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/user")
public class UserController {
	@Autowired
	private UserService userService;
	@Autowired
	private CategoryService categoryService;
	@Autowired
	private CartService cartService;
	@Autowired
	private OrderService orderService;
	@Autowired
	private CommonUtil commonUtil;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private ProductOrderRepository productOrderRepository;
	@Autowired
	private UserRepository userRepository;
	
	private UserDtls getLoggedInUserDetails(Principal p) {
		String email = p.getName();
		UserDtls userDtls = userService.getUserByEmail(email);
		return userDtls;
	}

	@GetMapping("/")
	public ResponseEntity<Map<String, Object>> dashboard(Principal p) {
		Map<String, Object> response = new HashMap<>();
		if (p != null) {
			UserDtls user = getLoggedInUserDetails(p);
			response.put("user", user);
			Integer countCart = cartService.getCountCart(user.getId());
			response.put("countCart", countCart);
		}
		List<Category> allActiveCategory = categoryService.getAllActiveCategory();
		response.put("categories", allActiveCategory);
		return ResponseEntity.ok(response);
	}

	@PostMapping("/addCart")
	public ResponseEntity<Map<String, String>> addToCart(@RequestParam Integer pid,
	                        @RequestParam Integer uid, HttpSession session) {
	    Map<String, String> response = new HashMap<>();
	    try {
	        Cart saveCart = cartService.saveCart(pid, uid);
	        session.setAttribute("succMsg", "Product added to cart");
	        response.put("status", "success");
	        response.put("message", "Product added to cart");
	    } catch (RuntimeException e) {
	        session.setAttribute("errorMsg", e.getMessage());
	        response.put("status", "error");
	        response.put("message", e.getMessage());
	    }
	    return ResponseEntity.ok(response);
	}

	@GetMapping("/cart")
	public ResponseEntity<Map<String, Object>> getCart(Principal p) {
		Map<String, Object> response = new HashMap<>();
		UserDtls user = getLoggedInUserDetails(p);
		List<Cart> carts = cartService.getCartsByUser(user.getId());
		response.put("carts", carts);
		if (!carts.isEmpty()) {
			Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
			response.put("totalOrderPrice", totalOrderPrice);
		}
		return ResponseEntity.ok(response);
	}

	@PostMapping("/cartQuantityUpdate")
	public ResponseEntity<Map<String, String>> updateCartQuantity(@RequestParam String sy,
	                                 @RequestParam Integer cid, HttpSession session) {
	    Map<String, String> response = new HashMap<>();
	    try {
	        cartService.updateQuantity(sy, cid);
	        session.setAttribute("succMsg", "Cart updated successfully");
	        response.put("status", "success");
	        response.put("message", "Cart updated successfully");
	    } catch (RuntimeException e) {
	        session.setAttribute("errorMsg", e.getMessage());
	        response.put("status", "error");
	        response.put("message", e.getMessage());
	    }
	    return ResponseEntity.ok(response);
	}

	@GetMapping("/proceed-payment")
	public ResponseEntity<Map<String, Object>> proceedPayment(Principal p, HttpSession session) {
	    Map<String, Object> response = new HashMap<>();
	    UserDtls user = getLoggedInUserDetails(p);
	    List<Cart> carts = cartService.getCartsByUser(user.getId());
	    if (carts.isEmpty()) {
	        return ResponseEntity.badRequest().body(Map.of("error", "Cart empty"));
	    }
	    for (Cart cart : carts) {
	        if (cart.getProduct().getStock() < cart.getQuantity()) {
	            return ResponseEntity.badRequest().body(Map.of("error", "Insufficient stock"));
	        }
	    }
	    response.put("ready", true);
	    return ResponseEntity.ok(response);
	}

	@GetMapping("/orders")
	public ResponseEntity<Map<String, Object>> getOrders(Principal p) {
		Map<String, Object> response = new HashMap<>();
	    UserDtls user = getLoggedInUserDetails(p);
	    List<Cart> carts = cartService.getCartsByUser(user.getId());
	    response.put("carts", carts);
	    if (!carts.isEmpty()) {
	        Cart lastCart = carts.get(carts.size() - 1);
	        double orderPrice = lastCart.getTotalOrderPrice();
	        double shipping = 50.0;
	        double tax = lastCart.getProduct().getDiscountPrice() * lastCart.getQuantity() * 0.18;
	        double totalOrderPrice = orderPrice + shipping + tax;
	        response.put("orderPrice", orderPrice);
	        response.put("shipping", shipping);
	        response.put("tax", tax);
	        response.put("totalOrderPrice", totalOrderPrice);
	    }
	    return ResponseEntity.ok(response);
	}

	@PostMapping("/save-order")
	public ResponseEntity<Map<String, String>> saveOrder(@RequestBody OrderRequest request, Principal p) {
	    Map<String, String> response = new HashMap<>();
	    try {
	        UserDtls user = getLoggedInUserDetails(p);
	        orderService.saveOrder(user.getId(), request);
	        response.put("status", "success");
	        response.put("message", "Order saved");
	    } catch (Exception e) {
	        response.put("status", "error");
	        response.put("message", e.getMessage());
	    }
	    return ResponseEntity.ok(response);
	}

	@GetMapping("/success")
	public ResponseEntity<Map<String, String>> orderSuccess() {
		return ResponseEntity.ok(Map.of("status", "success", "message", "Order placed successfully"));
	}

	@GetMapping("/user-orders")
	public ResponseEntity<List<ProductOrder>> myOrders(Principal p) {
		UserDtls loginUser = getLoggedInUserDetails(p);
		List<ProductOrder> orders = orderService.getOrdersByUser(loginUser.getId());
		return ResponseEntity.ok(orders);
	}

	@PostMapping("/update-status")
	public ResponseEntity<Map<String, String>> updateOrderStatus(@RequestParam Integer id, @RequestParam Integer st, HttpSession session, Principal principal) {
	    Map<String, String> response = new HashMap<>();
	    OrderStatus[] values = OrderStatus.values();
	    String status = null;
	    for (OrderStatus orderSt : values) {
	        if (orderSt.getId().equals(st)) {
	            status = orderSt.getName();
	            break;
	        }
	    }
	    if (status == null) {
	        return ResponseEntity.badRequest().body(Map.of("error", "Invalid status"));
	    }
	    ProductOrder updateOrder = orderService.updateOrderStatus(id, status);
	    if (updateOrder != null) {
	        if ("Cancelled".equalsIgnoreCase(status)) {
	            updateOrder.setCancelledBy("USER");
	            updateOrder.setAdminNote("Order cancelled by user");
	            productOrderRepository.save(updateOrder);
	        }
	        try {
	            commonUtil.sendMailForProductOrder(updateOrder, status);
	        } catch (Exception e) {
	            // log error
	        }
	        session.setAttribute("succMsg", "Status Updated");
	        response.put("status", "success");
	    } else {
	        session.setAttribute("errorMsg", "status not updated");
	        response.put("status", "error");
	    }
	    return ResponseEntity.ok(response);
	}

	@GetMapping("/profile")
	public ResponseEntity<UserDtls> profile(Principal p) {
		return ResponseEntity.ok(getLoggedInUserDetails(p));
	}

	@PostMapping("/update-profile")
	public ResponseEntity<Map<String, String>> updateProfile(@ModelAttribute UserDtls user, @RequestParam MultipartFile img, HttpSession session) {
	    Map<String, String> response = new HashMap<>();
		UserDtls updateUserProfile = userService.updateUserProfile(user, img);
		if (updateUserProfile != null) {
			session.setAttribute("succMsg", "Profile Updated");
			response.put("status", "success");
		} else {
			session.setAttribute("errorMsg", "Profile not updated");
			response.put("status", "error");
		}
		return ResponseEntity.ok(response);
	}

	@PostMapping("/change-password")
	public ResponseEntity<Map<String, String>> changePassword(
	        @RequestParam String currentPassword,
	        @RequestParam String newPassword,
	        @RequestParam String confirmPassword,
	        Principal p,
	        HttpSession session) {
	    Map<String, String> response = new HashMap<>();
	    UserDtls loggedInUserDetails = getLoggedInUserDetails(p);
	    if (!newPassword.equals(confirmPassword)) {
	        response.put("status", "error");
	        response.put("message", "New Password and Confirm Password do not match");
	        return ResponseEntity.ok(response);
	    }
	    boolean matches = passwordEncoder.matches(currentPassword, loggedInUserDetails.getPassword());
	    if (!matches) {
	        response.put("status", "error");
	        response.put("message", "Current Password incorrect");
	        return ResponseEntity.ok(response);
	    }
	    String encodePassword = passwordEncoder.encode(newPassword);
	    loggedInUserDetails.setPassword(encodePassword);
	    UserDtls updateUser = userService.updateUser(loggedInUserDetails);
	    if (updateUser != null) {
	        session.setAttribute("succMsg", "Password updated successfully");
	        response.put("status", "success");
	    } else {
	        response.put("status", "error");
	        response.put("message", "Password not updated");
	    }
	    return ResponseEntity.ok(response);
	}

	@PostMapping("/return-replace/request")
	public ResponseEntity<Map<String, String>> handleReturnReplaceRequest(@RequestBody Map<String, String> payload) {
	    try {
	        Integer orderId = Integer.parseInt(payload.get("orderId"));
	        String type = payload.get("type");
	        String reason = payload.get("reason");
	        String note = payload.get("note");

	        ProductOrder order = productOrderRepository.findById(orderId)
	                .orElseThrow(() -> new RuntimeException("Order not found"));

	        if (!"DELIVERED".equalsIgnoreCase(order.getStatus().trim())) {
	            return ResponseEntity.badRequest()
	                    .body(Map.of("error", "You can only request return/replace after delivery."));
	        }

	        if ("RETURN".equalsIgnoreCase(type)) {
	            order.setStatus("PENDING_RETURN");
	        } else if ("REPLACE".equalsIgnoreCase(type)) {
	            order.setStatus("PENDING_REPLACE");
	        }

	        order.setRequestType(type.toUpperCase());
	        order.setReturnReplaceReason(reason + (note != null ? " - " + note : ""));
	        productOrderRepository.save(order);

	        return ResponseEntity.ok(Map.of("message",
	                "Your " + type + " request has been submitted and is pending admin approval."));
	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity.status(500)
	                .body(Map.of("error", "Something went wrong: " + e.getMessage()));
	    }
	}

	@GetMapping("/users_orders")
	public ResponseEntity<List<ProductOrder>> viewUserOrders(Principal principal) {
	    UserDtls user = userRepository.findByEmail(principal.getName());
	    List<ProductOrder> orders = productOrderRepository.findByUserId(user.getId());
	    return ResponseEntity.ok(orders);
	}
}

