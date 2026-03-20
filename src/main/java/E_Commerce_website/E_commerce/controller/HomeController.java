package E_Commerce_website.E_commerce.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import E_Commerce_website.E_commerce.model.Category;
import E_Commerce_website.E_commerce.model.ContactMessage;
import E_Commerce_website.E_commerce.model.Product;
import E_Commerce_website.E_commerce.model.ProductOrder;
import E_Commerce_website.E_commerce.model.Review;
import E_Commerce_website.E_commerce.model.UserDtls;
import E_Commerce_website.E_commerce.repository.ContactMessageRepository;
import E_Commerce_website.E_commerce.service.CartService;
import E_Commerce_website.E_commerce.service.CategoryService;
import E_Commerce_website.E_commerce.service.OrderService;
import E_Commerce_website.E_commerce.service.ProductService;
import E_Commerce_website.E_commerce.service.ReviewService;
import E_Commerce_website.E_commerce.service.UserService;
import E_Commerce_website.E_commerce.util.CommonUtil;
import E_Commerce_website.E_commerce.util.OrderStatus;

import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
public class HomeController {

	@Autowired
	private CategoryService categoryService;

	@Autowired
	private ProductService productService;

	@Autowired
	private UserService userService;

	@Autowired
	private CommonUtil commonUtil;

	@Autowired
	private CartService cartService;
	
	@Autowired
	private  ReviewService reviewService;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

	@GetMapping("/")
	public ResponseEntity<Map<String, Object>> index() {
		List<Category> allActiveCategory = categoryService.getAllActiveCategory().stream()
				.sorted((c1, c2) -> c2.getId().compareTo(c1.getId())).limit(6).collect(Collectors.toList());
		List<Product> allActiveProducts = productService.getAllActiveProductsByCategoryName("")
		        .stream().sorted((p1,p2) -> p2.getId().compareTo(p1.getId()))
		        .limit(8).collect(Collectors.toList());

		Map<String, Object> response = new HashMap<>();
		response.put("categories", allActiveCategory);
		response.put("products", allActiveProducts);
		return ResponseEntity.ok(response);
	}
	

	@GetMapping("/products")
	public ResponseEntity<Map<String, Object>> products(
	                       @RequestParam(value = "categoryId", required = false) Integer categoryId,
	                       @RequestParam(defaultValue = "0") Integer pageNo,
	                       @RequestParam(defaultValue = "12") Integer pageSize,
	                       @RequestParam(defaultValue = "") String ch) {

	    List<Category> parentCategories = categoryService.getAllActiveCategory().stream()
	            .filter(c -> c.getParent() == null)
	            .collect(Collectors.toList());
	    Map<String, Object> response = new HashMap<>();
	    response.put("categories", parentCategories);
	    response.put("paramValue", categoryId);

	    if (categoryId == null) {
	        Page<Product> page = StringUtils.isEmpty(ch)
	                ? productService.getAllActiveProductPagination(pageNo, pageSize)
	                : productService.searchActiveProductPagination(pageNo, pageSize, ch);

	        response.put("showSubcategories", false);
	        response.put("products", page.getContent());
	        response.put("productsSize", page.getContent().size());
	        response.put("pageNo", page.getNumber());
	        response.put("totalElements", page.getTotalElements());
	        response.put("totalPages", page.getTotalPages());
	        response.put("isFirst", page.isFirst());
	        response.put("isLast", page.isLast());
	        return ResponseEntity.ok(response);
	    }

	    Category category = categoryService.getCategoryById(categoryId);
	    if (category == null) {
	        return ResponseEntity.badRequest().build();
	    }

	    boolean isParent = category.getSubcategories() != null && !category.getSubcategories().isEmpty();

	    if (isParent) {
	        response.put("showSubcategories", true);
	        response.put("subcategories", category.getSubcategories());
	        response.put("parentCategory", category);
	        return ResponseEntity.ok(response);
	    }

	    Page<Product> page = StringUtils.isEmpty(ch)
	            ? productService.getAllActiveProductPaginationByCategory(pageNo, pageSize, category)
	            : productService.searchActiveProductPagination(pageNo, pageSize, category, ch);

	    response.put("showSubcategories", false);
	    response.put("products", page.getContent());
	    response.put("productsSize", page.getContent().size());
	    response.put("pageNo", page.getNumber());
	    response.put("totalElements", page.getTotalElements());
	    response.put("totalPages", page.getTotalPages());
	    response.put("isFirst", page.isFirst());
	    response.put("isLast", page.isLast());

	    if (category.getParent() != null) {
	        response.put("parentCategory", category.getParent());
	    }

	    return ResponseEntity.ok(response);
	}


	@GetMapping("/product/{id}")
	public ResponseEntity<Map<String, Object>> viewProduct(@PathVariable Integer id,
	                          HttpServletRequest request,
	                          Principal principal) {
	    Product product = productService.getProductById(id);
	    if (product == null) {
	        return ResponseEntity.notFound().build();
	    }
	    Map<String, Object> response = new HashMap<>();
	    response.put("product", product);

	    UserDtls user = null;
	    if (principal != null) {
	        user = userService.getUserByEmail(principal.getName());
	        response.put("user", user);
	        Review userReview = reviewService.getUserReviewForProduct(user.getId(), id);
	        response.put("userReview", userReview);
	    }

	    String scheme = request.getScheme();
	    String serverName = request.getServerName();
	    int port = request.getServerPort();
	    String contextPath = request.getContextPath();
	    String baseUrl = scheme + "://" + serverName
	            + ((port == 80 || port == 443) ? "" : ":" + port)
	            + contextPath;
	    response.put("shareUrl", baseUrl + "/product/" + id);

	    response.put("reviews", reviewService.getReviewsByProduct(id));
	    response.put("ratingBreakdown", reviewService.getRatingBreakdown(id));
	    response.put("similarProducts", productService.getSimilarProducts(id));
	    
	    return ResponseEntity.ok(response);
	}



	@PostMapping("/product/{id}/review")
	public ResponseEntity<Map<String, String>> saveOrUpdateReview(@PathVariable Integer id,
	                                 @RequestParam Integer rating,
	                                 @RequestParam(required = false) String comment,
	                                 @RequestParam(required = false) Long reviewId,
	                                 @RequestParam(value = "mediaFiles", required = false) List<MultipartFile> mediaFiles,
	                                 Principal principal,
	                                 HttpSession session) {
	    Map<String, String> response = new HashMap<>();
	    try {
	        if (principal == null) {
	            response.put("error", "Please login to submit a review");
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
	        }

	        UserDtls user = userService.getUserByEmail(principal.getName());

	        if (reviewId != null) {
	            reviewService.updateReview(reviewId, rating, comment, user);
	            if (mediaFiles != null && !mediaFiles.isEmpty()) {
	                reviewService.addMediaToReview(reviewId, mediaFiles, user);
	            }
	            session.setAttribute("succMsg", "Your review was updated.");
	            response.put("status", "success");
	            response.put("message", "Review updated");
	        } else {
	            Review review = reviewService.saveReview(user.getId(), id, rating, comment);
	            if (mediaFiles != null && !mediaFiles.isEmpty()) {
	                reviewService.addMediaToReview(review.getId(), mediaFiles, user);
	            }
	            session.setAttribute("succMsg", "Review submitted. Thanks!");
	            response.put("status", "success");
	            response.put("message", "Review submitted");
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	        response.put("error", e.getMessage());
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	    return ResponseEntity.ok(response);
	}

	@DeleteMapping("/product/{id}/review/{reviewId}")
	public ResponseEntity<Map<String, String>> deleteReview(@PathVariable Integer id,
	                           @PathVariable Long reviewId,
	                           Principal principal,
	                           HttpSession session) {
	    Map<String, String> response = new HashMap<>();
	    if (principal == null) {
	        response.put("error", "Please login to delete your review");
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
	    }
	    try {
	        UserDtls user = userService.getUserByEmail(principal.getName());
	        reviewService.deleteReview(reviewId, user);
	        session.setAttribute("succMsg", "Your review was deleted successfully.");
	        response.put("status", "success");
	    } catch (Exception e) {
	        response.put("error", e.getMessage());
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	    return ResponseEntity.ok(response);
	}
	
	@DeleteMapping("/product/{id}/review/{reviewId}/media")
	public ResponseEntity<Map<String, String>> deleteReviewMedia(@PathVariable Integer id,
	                                @PathVariable Long reviewId,
	                                @RequestParam(value = "mediaIds", required = false) List<Long> mediaIds,
	                                Principal principal,
	                                HttpSession session) {
	    Map<String, String> response = new HashMap<>();
	    if (principal == null) {
	        response.put("error", "Please login to manage your review");
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
	    }
	    try {
	        if (mediaIds == null || mediaIds.isEmpty()) {
	            response.put("error", "Please select at least one photo or video to delete.");
	            return ResponseEntity.badRequest().body(response);
	        }

	        UserDtls user = userService.getUserByEmail(principal.getName());
	        reviewService.deleteMediaFromReview(reviewId, mediaIds, user);
	        session.setAttribute("succMsg", "Selected media deleted successfully.");
	        response.put("status", "success");
	    } catch (Exception e) {
	        response.put("error", e.getMessage());
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	    return ResponseEntity.ok(response);
	}



	@PostMapping("/saveUser")
	public ResponseEntity<Map<String, String>> saveUser(@ModelAttribute UserDtls user,
	                       @RequestParam("img") MultipartFile file,
	                       HttpSession session,
	                       HttpServletRequest request) {
	    Map<String, String> response = new HashMap<>();
	    try {
	        if (userService.existsEmail(user.getEmail())) {
	            response.put("status", "error");
	            response.put("message", "Email already exists");
	            return ResponseEntity.ok(response);
	        }

	        String imageName = file.isEmpty() ? "default.jpg" : UUID.randomUUID() + "_" + file.getOriginalFilename();
	        user.setProfileImage(imageName);

	        UserDtls savedUser = userService.saveUser(user);

	        if (savedUser != null) {
	            if (!file.isEmpty()) {
	                File saveDir = new ClassPathResource("static/img/profile_img").getFile();
	                Path path = Paths.get(saveDir.getAbsolutePath() + File.separator + imageName);
	                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
	            }
	            session.setAttribute("succMsg", "Registered successfully! Please login.");
	            response.put("status", "success");
            // Redirect handled client-side after registration
	        } else {
	            response.put("status", "error");
	            response.put("message", "Something went wrong on the server");
	        }
	    } catch (IOException e) {
	        response.put("status", "error");
	        response.put("message", "File upload error");
	    }
	    return ResponseEntity.ok(response);
	}


	@GetMapping("/search")
	public ResponseEntity<Map<String, Object>> searchProduct(@RequestParam String ch) {
		Map<String, Object> response = new HashMap<>();
		List<Product> searchProducts = productService.searchProduct(ch);
		response.put("products", searchProducts);
		response.put("categories", categoryService.getAllActiveCategory());
		return ResponseEntity.ok(response);
	}

	@GetMapping("/terms")
	public ResponseEntity<Map<String, String>> terms() {
		return ResponseEntity.ok(Map.of("content", "Terms and conditions content here."));
	}

	@GetMapping("/privacy")
	public ResponseEntity<Map<String, String>> privacy() {
		return ResponseEntity.ok(Map.of("content", "Privacy policy content here."));
	}

	@GetMapping("/faq")
	public ResponseEntity<Map<String, String>> faq() {
		return ResponseEntity.ok(Map.of("content", "FAQ content here."));
	}

	@PostMapping("/contact")
	public ResponseEntity<Map<String, String>> submitContactForm(
	            @RequestParam String name,
	            @RequestParam String email,
	            @RequestParam String subject,
	            @RequestParam String message,
	            @RequestParam(required = false) String phoneNumber) {

	    ContactMessage contactMessage = new ContactMessage();
	    contactMessage.setName(name);
	    contactMessage.setEmail(email);
	    contactMessage.setPhoneNumber(phoneNumber);
	    contactMessage.setSubject(subject);
	    contactMessage.setMessage(message);
	    contactMessage.setResolved(false);

	    contactMessageRepository.save(contactMessage);

	    return ResponseEntity.ok(Map.of("success", "Your message has been sent successfully!"));
	}

	@GetMapping("/aboutus")
	public ResponseEntity<Map<String, String>> aboutus() {
		return ResponseEntity.ok(Map.of("content", "About us content here."));
	}

	@GetMapping("/category/{id}")
	public ResponseEntity<Map<String, Object>> viewCategory(@PathVariable Integer id) {
	    Category category = categoryService.getCategoryById(id);
	    List<Product> products;
	    if(category.getSubcategories().isEmpty()) {
	        products = productService.getAllActiveProductsByCategory(category);
	    } else {
	        products = productService.getProductsByCategoryWithChildren(category);
	    }
	    Map<String, Object> response = new HashMap<>();
	    response.put("category", category);
	    response.put("products", products);
	    return ResponseEntity.ok(response);
	}
}

