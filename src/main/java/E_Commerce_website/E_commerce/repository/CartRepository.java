package E_Commerce_website.E_commerce.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.transaction.Transactional;
import E_Commerce_website.E_commerce.model.Cart;
import E_Commerce_website.E_commerce.model.UserDtls;

public interface CartRepository extends JpaRepository<Cart, Integer> {

    Cart findByProductIdAndUserId(Integer productId, Integer userId);

    Integer countByUserId(Integer userId);

    List<Cart> findByUserId(Integer userId);
    
    @Transactional
    @Modifying
    void deleteByUser(UserDtls user);

    // ✅ New method
    @Transactional
    @Modifying
    @Query("DELETE FROM Cart c WHERE c.product.id = :productId")
    void deleteByProductId(@Param("productId") Integer productId);
}
