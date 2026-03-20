package E_Commerce_website.E_commerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import E_Commerce_website.E_commerce.model.Product;
import E_Commerce_website.E_commerce.model.Review;
import E_Commerce_website.E_commerce.model.UserDtls;
import jakarta.transaction.Transactional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByProductIdOrderByCreatedAtDesc(Integer productId);

    long countByProductId(Integer productId);

    List<Review> findByProduct(Product product);

    Optional<Review> findByProductAndUser(Product product, UserDtls user);

    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.product = :product GROUP BY r.rating")
    List<Object[]> getRatingBreakdown(Product product);
    
    @Transactional
    @Modifying
    @Query("DELETE FROM Review r WHERE r.product.id = :productId")
    void deleteByProductId(@Param("productId") Integer productId);
    
}
