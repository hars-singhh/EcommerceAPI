package E_Commerce_website.E_commerce.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(length = 500)
	private String title;

	@Column(length = 5000)
	private String description;

	@ManyToOne
    @JoinColumn(name = "category_id")
	private Category category;

	private Double price;

	// Product.java
	@Column
	private Boolean codAvailable = Boolean.FALSE;

	@Column
	private Boolean returnAvailable = Boolean.FALSE;

	@Column
	private Boolean replacementAvailable = Boolean.FALSE;

	@Column
	private Boolean freeShipping = Boolean.FALSE;

	private int  stock;

	private String image;

	private int discount;
	
	private Double discountPrice;
	
	private Boolean isActive;
	
	// inside Product class (add imports if needed)
	@Column(name = "avg_rating", nullable = true)
	private Double avgRating; // average rating (nullable when no reviews)

	@Column(name = "review_count", nullable = true)
	private Integer reviewCount; // number of reviews
	

}
