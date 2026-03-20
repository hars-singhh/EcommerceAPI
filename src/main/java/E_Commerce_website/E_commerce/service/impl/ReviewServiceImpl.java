package E_Commerce_website.E_commerce.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import E_Commerce_website.E_commerce.model.Product;
import E_Commerce_website.E_commerce.model.Review;
import E_Commerce_website.E_commerce.model.ReviewMedia;
import E_Commerce_website.E_commerce.model.UserDtls;
import E_Commerce_website.E_commerce.repository.ProductRepository;
import E_Commerce_website.E_commerce.repository.ReviewMediaRepository;
import E_Commerce_website.E_commerce.repository.ReviewRepository;
import E_Commerce_website.E_commerce.repository.UserRepository;
import E_Commerce_website.E_commerce.service.RatingStats;
import E_Commerce_website.E_commerce.service.ReviewService;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ReviewMediaRepository reviewMediaRepository;

    private final String UPLOAD_DIR = "uploads/reviews/";
    

    public ReviewServiceImpl(ReviewRepository reviewRepository,
                             ProductRepository productRepository,
                             UserRepository userRepository,
                             ReviewMediaRepository reviewMediaRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.reviewMediaRepository = reviewMediaRepository;
    }

    @Override
    public List<Review> getReviewsByProduct(Integer productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    @Override
    @Transactional
    public Review saveReview(Integer userId, Integer productId, Integer rating, String comment) throws Exception {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new Exception("Product not found"));
        UserDtls user = userRepository.findById(userId)
                .orElseThrow(() -> new Exception("User not found"));

        if (rating == null || rating < 1 || rating > 5) {
            throw new Exception("Rating must be between 1 and 5");
        }

        Review existingReview = reviewRepository.findByProductAndUser(product, user).orElse(null);

        if (existingReview != null) {
            int oldRating = existingReview.getRating();
            existingReview.setRating(rating);
            existingReview.setComment(comment);

            int reviewCount = product.getReviewCount() == null ? 0 : product.getReviewCount();
            double currentAvg = product.getAvgRating() == null ? 0.0 : product.getAvgRating();

            double total = currentAvg * reviewCount;
            total = total - oldRating + rating;
            double newAvg = reviewCount == 0 ? rating : total / reviewCount;

            product.setAvgRating(Math.round(newAvg * 100.0) / 100.0);
            productRepository.save(product);

            return reviewRepository.save(existingReview);

        } else {
            Review newReview = new Review();
            newReview.setProduct(product);
            newReview.setUser(user);
            newReview.setRating(rating);
            newReview.setComment(comment);
            newReview.setCreatedAt(LocalDateTime.now());

            int reviewCount = product.getReviewCount() == null ? 0 : product.getReviewCount();
            double currentAvg = product.getAvgRating() == null ? 0.0 : product.getAvgRating();

            double newAvg = ((currentAvg * reviewCount) + rating) / (reviewCount + 1);
            product.setAvgRating(Math.round(newAvg * 100.0) / 100.0);
            product.setReviewCount(reviewCount + 1);

            productRepository.save(product);
            return reviewRepository.save(newReview);
        }
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId, UserDtls user) throws Exception {
        Review existingReview = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new Exception("Review not found"));

        if (!existingReview.getUser().getId().equals(user.getId())) {
            throw new Exception("You are not authorized to delete this review");
        }

        // Delete all media files linked to this review
        List<ReviewMedia> mediaList = reviewMediaRepository.findByReview(existingReview);
        for (ReviewMedia media : mediaList) {
            deleteFile(media.getMediaUrl());
        }
        reviewMediaRepository.deleteAll(mediaList);

        Product product = existingReview.getProduct();
        int oldRating = existingReview.getRating();

        reviewRepository.delete(existingReview);

        int reviewCount = product.getReviewCount() == null ? 0 : product.getReviewCount();
        double currentAvg = product.getAvgRating() == null ? 0.0 : product.getAvgRating();

        if (reviewCount <= 1) {
            product.setAvgRating(0.0);
            product.setReviewCount(0);
        } else {
            double total = currentAvg * reviewCount;
            total = total - oldRating;
            double newAvg = total / (reviewCount - 1);
            product.setAvgRating(Math.round(newAvg * 100.0) / 100.0);
            product.setReviewCount(reviewCount - 1);
        }

        productRepository.save(product);
    }

    @Override
    public Map<Integer, RatingStats> getRatingBreakdown(Integer productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return Map.of();

        long total = reviewRepository.countByProductId(productId);
        if (total == 0) return Map.of();

        Map<Integer, RatingStats> breakdown = new HashMap<>();

        List<Object[]> raw = reviewRepository.getRatingBreakdown(product);
        for (Object[] row : raw) {
            Integer rating = (Integer) row[0];
            Long count = (Long) row[1];
            double percent = (count * 100.0) / total;
            breakdown.put(rating, new RatingStats(count, percent));
        }

        for (int i = 1; i <= 5; i++) {
            breakdown.putIfAbsent(i, new RatingStats(0, 0.0));
        }

        return breakdown;
    }

    @Override
    public Review getUserReviewForProduct(Integer userId, Integer productId) {
        Product product = productRepository.findById(productId).orElse(null);
        UserDtls user = userRepository.findById(userId).orElse(null);

        if (product == null || user == null) {
            return null;
        }
        return reviewRepository.findByProductAndUser(product, user).orElse(null);
    }

    @Override
    public void addReview(Product product, UserDtls user, int rating, String comment) {
        Review review = new Review();
        review.setProduct(product);
        review.setUser(user);
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(LocalDateTime.now());
        reviewRepository.save(review);
    }

    @Override
    public void updateReview(Long reviewId, int rating, String comment, UserDtls user) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized action");
        }

        review.setRating(rating);
        review.setComment(comment);
        review.setUpdatedAt(LocalDateTime.now());
        reviewRepository.save(review);
    }

 // ✅ Add media
    @Transactional
    @Override
    public void addMediaToReview(Long reviewId, List<MultipartFile> mediaFiles, UserDtls user) throws Exception {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new Exception("Review not found"));

        if (!review.getUser().getId().equals(user.getId())) {
            throw new Exception("You cannot add media to someone else's review");
        }

        // ✅ Permanent storage location (uploads/reviews under project root)
        String uploadRoot = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "reviews";
        File uploadDir = new File(uploadRoot);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        for (MultipartFile file : mediaFiles) {
            if (!file.isEmpty()) {
                String originalName = file.getOriginalFilename();
                String fileName = System.currentTimeMillis() + "_" + originalName;

                Path filePath = Paths.get(uploadRoot, fileName);
                file.transferTo(filePath.toFile()); // ✅ save to permanent folder

                // ✅ Determine type
                String fileType = file.getContentType() != null && file.getContentType().startsWith("video")
                        ? "VIDEO"
                        : "IMAGE";

                // ✅ Save metadata in DB (relative URL for serving)
                ReviewMedia media = new ReviewMedia();
                media.setMediaUrl("/uploads/reviews/" + fileName);
                media.setMediaType(fileType);
                media.setReview(review);

                review.getMediaList().add(media);
            }
        }

        reviewRepository.save(review);
    }


    // ✅ Delete selected media
    @Override
    @Transactional
    public void deleteMediaFromReview(Long reviewId, List<Long> mediaIds, UserDtls user) throws Exception {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new Exception("Review not found"));

        if (!review.getUser().getId().equals(user.getId())) {
            throw new Exception("You cannot delete media from someone else's review");
        }

        List<ReviewMedia> mediaList = reviewMediaRepository.findAllById(mediaIds);

        for (ReviewMedia media : mediaList) {
            if (media.getReview().getId().equals(reviewId)) {
                review.getMediaList().remove(media);
                reviewMediaRepository.delete(media);
            }
        }
    }

    // --- Helpers ---
    private String getMediaType(String contentType) {
        if (contentType == null) return "UNKNOWN";
        if (contentType.startsWith("image")) return "IMAGE";
        if (contentType.startsWith("video")) return "VIDEO";
        return "UNKNOWN";
    }

    private void deleteFile(String filePath) {
        try {
            File file = new File(filePath.replaceFirst("/", "")); // remove leading slash
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
