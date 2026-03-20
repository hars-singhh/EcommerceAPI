package E_Commerce_website.E_commerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import E_Commerce_website.E_commerce.model.Review;
import E_Commerce_website.E_commerce.model.ReviewMedia;
import jakarta.transaction.Transactional;

public interface ReviewMediaRepository extends JpaRepository<ReviewMedia, Long> {
    List<ReviewMedia> findByReview(Review review);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM ReviewMedia rm WHERE rm.review.id IN (SELECT r.id FROM Review r WHERE r.product.id = :productId)")
    void deleteByReviewProductId(@Param("productId") Integer productId);
    
}
