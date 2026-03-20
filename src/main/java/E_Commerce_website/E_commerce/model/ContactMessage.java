package E_Commerce_website.E_commerce.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "contact_messages")
public class ContactMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    
    @Column(length = 10)
    private String phoneNumber;

    private String subject;
   
    @Column(length = 2000)
    private String message;

@Column(updatable = false)
@CreationTimestamp
private LocalDateTime createdAt;

@Column(nullable = false)
private Boolean resolved = Boolean.FALSE;


}
