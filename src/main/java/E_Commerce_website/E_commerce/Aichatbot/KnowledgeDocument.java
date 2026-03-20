package E_Commerce_website.E_commerce.Aichatbot;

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
public class KnowledgeDocument {
    private String id;          // e.g. "product:123"
    private String title;
    private String content;     // text body used for embeddings
    private String metadata;    // json string: type/product/category/url etc.
    private float[] embedding;

    // constructors, getters, setters
}

