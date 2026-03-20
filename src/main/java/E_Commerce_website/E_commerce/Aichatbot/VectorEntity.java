package E_Commerce_website.E_commerce.Aichatbot;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data


@Entity
@Table(name="vectors")
public class VectorEntity {
    @Id
    private String id;
    private String title;
    @Column(length=4000)
    private String content;
    @Column(length=4000)
    private String metadata;
    @Column(columnDefinition = "CLOB")
    private String embeddingJson; // store float[] as JSON
    // getters/setters
}

