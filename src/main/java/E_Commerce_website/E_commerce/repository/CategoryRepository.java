package E_Commerce_website.E_commerce.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import E_Commerce_website.E_commerce.model.Category;


public interface CategoryRepository extends JpaRepository<Category, Integer> {

	public Boolean existsByName(String name);

	public List<Category> findByIsActiveTrue();

    Optional<Category> findByName(String name);

}
