package E_Commerce_website.E_commerce.repository;


import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import E_Commerce_website.E_commerce.model.ProductOrder;
import jakarta.transaction.Transactional;


public interface ProductOrderRepository extends JpaRepository<ProductOrder, Integer> {

	List<ProductOrder> findByUserId(Integer userId);
	
	@Query("SELECT o FROM ProductOrder o WHERE LOWER(o.orderId) = LOWER(:orderId)")
	ProductOrder findByOrderId( @Param("orderId") String orderId);
	
	@Query("SELECT o FROM ProductOrder o WHERE o.requestType IS NOT NULL")
	List<ProductOrder> findAllReturnReplaceRequests();
	
    List<ProductOrder> findByRequestTypeIsNotNull();

    @Query("SELECT o FROM ProductOrder o WHERE o.orderDate BETWEEN :start AND :end")
    Page<ProductOrder> findByOrderDateBetween(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

	Page<ProductOrder> findByProduct_TitleContainingIgnoreCase(String productName, Pageable pageable);

	Page<ProductOrder> findByOrderDate(LocalDate date, Pageable pageable);
	
	  @Transactional
	    @Modifying
	    @Query("DELETE FROM ProductOrder o WHERE o.product.id = :productId")
	    void deleteByProductId(@Param("productId") Integer productId);
	
}