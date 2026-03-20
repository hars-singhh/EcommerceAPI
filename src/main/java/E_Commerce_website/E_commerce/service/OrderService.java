package E_Commerce_website.E_commerce.service;


import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import E_Commerce_website.E_commerce.model.OrderRequest;
import E_Commerce_website.E_commerce.model.ProductOrder;



public interface OrderService {

	public void saveOrder(Integer userid, OrderRequest orderRequest) throws Exception;

	public List<ProductOrder> getOrdersByUser(Integer userId);

	public ProductOrder updateOrderStatus(Integer id, String status);

	public List<ProductOrder> getAllOrders();

	public ProductOrder getOrdersByOrderId(String orderId);
	
	public Page<ProductOrder> getAllOrdersPagination(Integer pageNo,Integer pageSize);
	
	// In OrderService.java
	public void validateCartStock(Integer userId) throws Exception;

	ProductOrder save(ProductOrder order);

	Page<ProductOrder> getOrdersByDatePagination(LocalDate date, Integer pageNo, Integer pageSize);

	Page<ProductOrder> getOrdersByProductNamePagination(String productName, Integer pageNo, Integer pageSize);


	Page<ProductOrder> searchByDate(LocalDate date, Pageable pageable);


	Page<ProductOrder> searchByProductName(String productName, Pageable pageable);




}
