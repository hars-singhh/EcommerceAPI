package E_Commerce_website.E_commerce.service.impl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import E_Commerce_website.E_commerce.model.Category;
import E_Commerce_website.E_commerce.model.Product;
import E_Commerce_website.E_commerce.repository.CartRepository;
import E_Commerce_website.E_commerce.repository.ProductOrderRepository;
import E_Commerce_website.E_commerce.repository.ProductRepository;
import E_Commerce_website.E_commerce.repository.ReviewMediaRepository;
import E_Commerce_website.E_commerce.repository.ReviewRepository;
import E_Commerce_website.E_commerce.service.CategoryService;
import E_Commerce_website.E_commerce.service.ProductService;
import jakarta.transaction.Transactional;

@Service
public   class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ProductOrderRepository productOrderRepository;

    @Autowired
    private ReviewMediaRepository reviewMediaRepository;

    @Autowired
    private CategoryService categoryService;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Page<Product> getAllProductsPagination(Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return productRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public Boolean deleteProduct(Integer id) {
        Product product = productRepository.findById(id).orElse(null);
        if (!ObjectUtils.isEmpty(product)) {
            try {
                reviewMediaRepository.deleteByReviewProductId(id);
                reviewRepository.deleteByProductId(id);
                cartRepository.deleteByProductId(id);
                productOrderRepository.deleteByProductId(id);
                productRepository.delete(product);
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }
        return false;
    }

    @Override
    public Product getProductById(Integer id) {
        return productRepository.findById(id).orElse(null);
    }

    @Override
    public Product updateProduct(Product product, MultipartFile image) {
        Product dbProduct = getProductById(product.getId());
        if (ObjectUtils.isEmpty(dbProduct)) return null;

        String imageName = image.isEmpty() ? dbProduct.getImage() : image.getOriginalFilename();

        dbProduct.setTitle(product.getTitle());
        dbProduct.setDescription(product.getDescription());

        Category category = categoryService.getCategoryById(product.getCategory().getId());
        dbProduct.setCategory(category);

        dbProduct.setPrice(product.getPrice());
        dbProduct.setStock(product.getStock());
        dbProduct.setImage(imageName);
        dbProduct.setIsActive(product.getIsActive());
        dbProduct.setDiscount(product.getDiscount());

        dbProduct.setCodAvailable(Boolean.TRUE.equals(product.getCodAvailable()));
        dbProduct.setReturnAvailable(Boolean.TRUE.equals(product.getReturnAvailable()));
        dbProduct.setReplacementAvailable(Boolean.TRUE.equals(product.getReplacementAvailable()));
        dbProduct.setFreeShipping(Boolean.TRUE.equals(product.getFreeShipping()));

        double discountAmount = product.getPrice() * (product.getDiscount() / 100.0);
        dbProduct.setDiscountPrice(product.getPrice() - discountAmount);

        Product updatedProduct = productRepository.save(dbProduct);

        if (!ObjectUtils.isEmpty(updatedProduct) && !image.isEmpty()) {
            try {
                File saveFile = new ClassPathResource("static/img").getFile();
                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "product_img"
                        + File.separator + image.getOriginalFilename());
                Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return updatedProduct;
    }

    // ================= Active Products =================

    @Override
    public List<Product> getAllActiveProducts() {
        return productRepository.findByIsActiveTrue();
    }

    @Override
    public List<Product> getAllActiveProductsByCategory(Category category) {
        if (category == null) return productRepository.findByIsActiveTrue();
        return getProductsByCategoryWithChildren(category);
    }

    @Override
    public List<Product> getAllActiveProductsByCategoryName(String categoryName) {
        if (categoryName == null || categoryName.isEmpty()) {
            return productRepository.findByIsActiveTrue();
        }
        Category category = categoryService.getCategoryByName(categoryName);
        if (category == null) return new ArrayList<>();
        return getProductsByCategoryWithChildren(category);
    }


    // ================= Pagination =================

    @Override
    public Page<Product> getAllActiveProductPagination(Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return productRepository.findByIsActiveTrue(pageable);
    }

    @Override
    public Page<Product> getAllActiveProductPaginationByCategory(Integer pageNo, Integer pageSize, Category category) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        List<Product> products = getProductsByCategoryWithChildren(category);
        int start = Math.min((int) pageable.getOffset(), products.size());
        int end = Math.min((start + pageable.getPageSize()), products.size());
        return new PageImpl<>(products.subList(start, end), pageable, products.size());
    }

    @Override
    public Page<Product> getAllActiveProductPaginationByCategoryName(Integer pageNo, Integer pageSize, String categoryName) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);

        if (categoryName == null || categoryName.isEmpty()) {
            return productRepository.findByIsActiveTrue(pageable);
        }

        Category category = categoryService.getCategoryByName(categoryName);
        if (category == null) return new PageImpl<>(new ArrayList<>(), pageable, 0);

        // Get all products recursively (parent + subcategories)
        List<Product> products = getProductsByCategoryWithChildren(category);

        // Pagination logic: slice the list
        int start = Math.min((int) pageable.getOffset(), products.size());
        int end = Math.min((start + pageable.getPageSize()), products.size());
        List<Product> pageContent = products.subList(start, end);

        return new PageImpl<>(pageContent, pageable, products.size());
    }



    @Override
    public Page<Product> searchProductPagination(Integer pageNo, Integer pageSize, String ch) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return productRepository.searchByTitleOrCategoryName(ch, pageable);
    }

    @Override
    public Page<Product> searchActiveProductPagination(Integer pageNo, Integer pageSize, Category category, String ch) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        List<Product> filtered = new ArrayList<>();
        for (Product p : productRepository.searchByTitleOrCategoryName(ch)) {
            if (category == null || p.getCategory().getId().equals(category.getId())) filtered.add(p);
        }
        int start = Math.min((int) pageable.getOffset(), filtered.size());
        int end = Math.min((start + pageable.getPageSize()), filtered.size());
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

@Override
public Page<Product> searchActiveProductPaginationByCategoryName(Integer pageNo, Integer pageSize, String categoryName, String ch) {
    Pageable pageable = PageRequest.of(pageNo, pageSize);

    Page<Product> page;
    if (ch == null || ch.isEmpty()) {
        page = getAllActiveProductPaginationByCategoryName(pageNo, pageSize, categoryName);
    } else {
        List<Product> filtered = new ArrayList<>();
        Category category = null;
        if (categoryName != null && !categoryName.isEmpty()) {
            category = categoryService.getCategoryByName(categoryName);
        }

        List<Product> searchResults = productRepository.searchByTitleOrCategoryName(ch);
        if (category != null) {
            for (Product p : searchResults) {
                if (p.getCategory().getId().equals(category.getId())) filtered.add(p);
            }
        } else {
            filtered.addAll(searchResults);
        }
        page = new PageImpl<>(filtered, pageable, filtered.size());
    }
    return page;
}
    @Override
    public List<Product> getSimilarProducts(Integer productId) {
        Product product = getProductById(productId);
        if (product == null) return new ArrayList<>();
        return productRepository.findSimilarProducts(product.getCategory(), productId);
    }

    @Override
    public List<Product> getProductsByCategoryWithChildren(Category parent) {
        List<Product> products = new ArrayList<>();
        if (parent == null) return products;

        if (parent.getSubcategories().isEmpty()) {
            products.addAll(productRepository.findByCategory(parent));
        } else {
            for (Category sub : parent.getSubcategories()) {
                products.addAll(getProductsByCategoryWithChildren(sub));
            }
        }
        return products;
    }

   @Override 
    public List<Product> searchProduct(String ch) { 
    	return productRepository.searchByTitleOrCategoryName(ch);
    	}

   @Override
   public Page<Product> searchActiveProductPagination(Integer pageNo, Integer pageSize, String keyword) {
	    Pageable pageable = PageRequest.of(pageNo, pageSize);
	    return productRepository.findByTitleContainingIgnoreCaseAndIsActiveTrue(keyword, pageable);
	}

}
