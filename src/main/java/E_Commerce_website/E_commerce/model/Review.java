package E_Commerce_website.E_commerce.model;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // product being reviewed
    @ManyToOne
    private Product product;

    // user who wrote review
    @ManyToOne
    private UserDtls user;

    // rating 1..5
    private Integer rating;

    @Column(length = 2000)
    private String comment;


    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt; 
    

    @OneToMany(mappedBy = "review", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReviewMedia> mediaList = new ArrayList<>();

}
