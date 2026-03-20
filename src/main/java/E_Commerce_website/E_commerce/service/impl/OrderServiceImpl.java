package E_Commerce_website.E_commerce.service.impl;


import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import E_Commerce_website.E_commerce.model.Cart;
import E_Commerce_website.E_commerce.model.OrderAddress;
import E_Commerce_website.E_commerce.model.OrderRequest;
import E_Commerce_website.E_commerce.model.Product;
import E_Commerce_website.E_commerce.model.ProductOrder;
import E_Commerce_website.E_commerce.model.UserDtls;
import E_Commerce_website.E_commerce.repository.CartRepository;
import E_Commerce_website.E_commerce.repository.ProductOrderRepository;
import E_Commerce_website.E_commerce.repository.ProductRepository;
import E_Commerce_website.E_commerce.service.OrderService;
import E_Commerce_website.E_commerce.util.CommonUtil;
import E_Commerce_website.E_commerce.util.OrderStatus;
import org.springframework.transaction.annotation.Transactional;



@Service
public class OrderServiceImpl implements OrderService {

	@Autowired
	private ProductOrderRepository orderRepository;

	@Autowired
	private CartRepository cartRepository;
	@Autowired
	private ProductRepository productRepository;


	@Autowired
	private CommonUtil commonUtil;

	// ✅ 1. New method to validate stock only
    @Override
    public void validateCartStock(Integer userId) throws Exception {
        List<Cart> carts = cartRepository.findByUserId(userId);

        for (Cart cart : carts) {
            Product product = cart.getProduct();
            if (product.getStock() < cart.getQuantity()) {
                throw new Exception("Only " + product.getStock() + " items left for product: " + product.getTitle());
            }
        }
    }

    // ✅ 2. Order placement logic (unchanged)
    @Override
    @Transactional
    public void saveOrder(Integer userId, OrderRequest orderRequest) throws Exception {
        List<Cart> carts = cartRepository.findByUserId(userId);

        for (Cart cart : carts) {
            Product product = cart.getProduct();

            // Stock is already validated in "Proceed", but double-check for safety
            if (product.getStock() < cart.getQuantity()) {
                throw new Exception("Only " + product.getStock() + " items left for product: " + product.getTitle());
            }

            // Reduce stock
            product.setStock(product.getStock() - cart.getQuantity());

            // Build the order object
            ProductOrder order = new ProductOrder();
            order.setOrderId(UUID.randomUUID().toString());
            order.setOrderDate(LocalDate.now());
            order.setProduct(product);
            order.setPrice(product.getDiscountPrice());
            order.setQuantity(cart.getQuantity());
            order.setUser(cart.getUser());
            order.setStatus(OrderStatus.IN_PROGRESS.getName());
            order.setPaymentType(orderRequest.getPaymentType());

            OrderAddress address = new OrderAddress();
            address.setFirstName(orderRequest.getFirstName());
            address.setLastName(orderRequest.getLastName());
            address.setEmail(orderRequest.getEmail());
            address.setMobileNo(orderRequest.getMobileNo());
            address.setAddress(orderRequest.getAddress());
            address.setCity(orderRequest.getCity());
            address.setState(orderRequest.getState());
            address.setPincode(orderRequest.getPincode());
            order.setOrderAddress(address);

            // Save product stock & order
            productRepository.save(product);
            ProductOrder savedOrder = orderRepository.save(order);

            // Clear cart
            resetCart(cart.getUser());

            // Send confirmation mail (optional)
             commonUtil.sendMailForProductOrder(savedOrder, "success");
        }
    }

    private void resetCart(UserDtls user) {
        cartRepository.deleteByUser(user);
    }
	
	@Override
	public List<ProductOrder> getOrdersByUser(Integer userId) {
		List<ProductOrder> orders = orderRepository.findByUserId(userId);
		return orders;
	}

	@Override
	public ProductOrder updateOrderStatus(Integer id, String status) {
		Optional<ProductOrder> findById = orderRepository.findById(id);
		if (findById.isPresent()) {
			ProductOrder productOrder = findById.get();
			productOrder.setStatus(status);
			ProductOrder updateOrder = orderRepository.save(productOrder);
			return updateOrder;
		}
		return null;
	}

	@Override
	public List<ProductOrder> getAllOrders() {
		return orderRepository.findAll();
	}

	@Override
	public Page<ProductOrder> getAllOrdersPagination(Integer pageNo, Integer pageSize) {
		Pageable pageable = PageRequest.of(pageNo, pageSize);
		return orderRepository.findAll(pageable);

	}

	@Override
	public ProductOrder getOrdersByOrderId(String orderId) {
		return orderRepository.findByOrderId(orderId);
	}
	@Override
	public ProductOrder save(ProductOrder order) {
	    return orderRepository.save(order);
	}
	
	@Override
	public Page<ProductOrder> searchByDate(LocalDate date, Pageable pageable) {
	    return orderRepository.findByOrderDate(date, pageable);
	}

	@Override
	public Page<ProductOrder> searchByProductName(String productName, Pageable pageable) {
	    return orderRepository.findByProduct_TitleContainingIgnoreCase(productName, pageable);
	}


	@Override
	public Page<ProductOrder> getOrdersByDatePagination(LocalDate date, Integer pageNo, Integer pageSize) {
	    Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("orderDate").descending());
	    LocalDate start = date;
	    LocalDate end = date;
	    return orderRepository.findByOrderDateBetween(start, end, pageable);
	}


	@Override
	public Page<ProductOrder> getOrdersByProductNamePagination(String productName, Integer pageNo, Integer pageSize) {
	    Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("orderDate").descending());
	    return orderRepository.findByProduct_TitleContainingIgnoreCase(productName, pageable);
	}

	


}