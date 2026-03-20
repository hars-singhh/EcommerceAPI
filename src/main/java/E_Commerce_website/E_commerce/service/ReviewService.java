package E_Commerce_website.E_commerce.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import E_Commerce_website.E_commerce.model.Product;
import E_Commerce_website.E_commerce.model.Review;
import E_Commerce_website.E_commerce.model.UserDtls;

public interface ReviewService {
    List<Review> getReviewsByProduct(Integer productId);
    Review saveReview(Integer userId, Integer productId, Integer rating, String comment) throws Exception;

    Map<Integer, RatingStats> getRatingBreakdown(Integer productId);
    Review getUserReviewForProduct(Integer userId, Integer productId);

    void deleteReview(Long reviewId, UserDtls user) throws Exception;
    void addReview(Product product, UserDtls user, int rating, String comment);
    void updateReview(Long reviewId, int rating, String comment, UserDtls user);

    // 🔹 New methods for media handling
    void addMediaToReview(Long reviewId, List<MultipartFile> mediaFiles, UserDtls user) throws Exception;
    void deleteMediaFromReview(Long reviewId, List<Long> mediaIds, UserDtls user) throws Exception;
}
