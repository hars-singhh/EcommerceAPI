package E_Commerce_website.E_commerce.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import E_Commerce_website.E_commerce.model.Category;
import E_Commerce_website.E_commerce.model.Product;

public interface ProductService {

    Product saveProduct(Product product);

    List<Product> getAllProducts();

    Boolean deleteProduct(Integer id);

    Product getProductById(Integer id);

    Product updateProduct(Product product, MultipartFile file);

    // Active products
    List<Product> getAllActiveProducts();                         // all active products
    List<Product> getAllActiveProductsByCategory(Category category); // active products by Category
    List<Product> getAllActiveProductsByCategoryName(String categoryName);

    List<Product> searchProduct(String ch);

    // Pagination
    Page<Product> getAllProductsPagination(Integer pageNo, Integer pageSize);  // admin
    Page<Product> getAllActiveProductPagination(Integer pageNo, Integer pageSize);  // active products
    Page<Product> getAllActiveProductPaginationByCategory(Integer pageNo, Integer pageSize, Category category);
    Page<Product> getAllActiveProductPaginationByCategoryName(Integer pageNo, Integer pageSize, String categoryName);

    Page<Product> searchProductPagination(Integer pageNo, Integer pageSize, String ch);
    Page<Product> searchActiveProductPagination(Integer pageNo, Integer pageSize, Category category, String ch);
    Page<Product> searchActiveProductPaginationByCategoryName(Integer pageNo, Integer pageSize, String categoryName, String ch);

    List<Product> getSimilarProducts(Integer productId);

    List<Product> getProductsByCategoryWithChildren(Category parent); // recursive for subcategories

	Page<Product> searchActiveProductPagination(Integer pageNo, Integer pageSize, String keyword);
}
