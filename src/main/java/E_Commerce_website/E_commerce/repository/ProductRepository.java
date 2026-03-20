package E_Commerce_website.E_commerce.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import E_Commerce_website.E_commerce.model.Category;
import E_Commerce_website.E_commerce.model.Product;
import jakarta.transaction.Transactional;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Get all active products
    List<Product> findByIsActiveTrue();

    Page<Product> findByIsActiveTrue(Pageable pageable);

    // Get products by category (entity)
    List<Product> findByCategory(Category category);

    Page<Product> findByCategory(Category category, Pageable pageable);

    // 🔹 Search products by title or category name (case-insensitive)
    @Query("SELECT p FROM Product p WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :ch, '%')) " +
           "OR LOWER(p.category.name) LIKE LOWER(CONCAT('%', :ch, '%'))")
    List<Product> searchByTitleOrCategoryName(@Param("ch") String ch);

    @Query("SELECT p FROM Product p WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :ch, '%')) " +
           "OR LOWER(p.category.name) LIKE LOWER(CONCAT('%', :ch, '%'))")
    Page<Product> searchByTitleOrCategoryName(@Param("ch") String ch, Pageable pageable);

    // 🔹 Search only active products
    @Query("SELECT p FROM Product p WHERE p.isActive = true AND " +
           "(LOWER(p.title) LIKE LOWER(CONCAT('%', :ch, '%')) OR LOWER(p.category.name) LIKE LOWER(CONCAT('%', :ch, '%')))")
    Page<Product> searchActiveProducts(@Param("ch") String ch, Pageable pageable);

    // Find similar products in the same category excluding current product
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.id <> :productId")
    List<Product> findSimilarProducts(@Param("category") Category category,
                                      @Param("productId") Integer productId);

    // Fix null Boolean fields
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.codAvailable = false WHERE p.codAvailable IS NULL")
    int setCodFalseWhereNull();

    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.returnAvailable = false WHERE p.returnAvailable IS NULL")
    int setReturnFalseWhereNull();

    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.replacementAvailable = false WHERE p.replacementAvailable IS NULL")
    int setReplacementFalseWhereNull();

    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.freeShipping = false WHERE p.freeShipping IS NULL")
    int setShippingFalseWhereNull();

	Page<Product> findByTitleContainingIgnoreCaseAndIsActiveTrue(String keyword, Pageable pageable);
}
