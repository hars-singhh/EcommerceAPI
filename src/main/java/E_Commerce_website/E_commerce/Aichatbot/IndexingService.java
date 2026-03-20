package E_Commerce_website.E_commerce.Aichatbot;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import E_Commerce_website.E_commerce.model.Category;
import E_Commerce_website.E_commerce.model.Product;
import E_Commerce_website.E_commerce.repository.CategoryRepository;
import E_Commerce_website.E_commerce.repository.ProductRepository;

@Service
public class IndexingService {
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;
    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStore;

    public IndexingService(ProductRepository productRepo,
                           CategoryRepository categoryRepo,
                           EmbeddingService embeddingService,
                           VectorStoreService vectorStore) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
        this.embeddingService = embeddingService;
        this.vectorStore = vectorStore;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void indexSiteContent() {
        try {
            // Index products
            for (Product p : productRepo.findAll()) {
                String content = buildProductContent(p);
                float[] emb = embeddingService.embedText(content);
                KnowledgeDocument doc = new KnowledgeDocument();
                doc.setId("product:" + p.getId());
                doc.setTitle(p.getTitle());
                doc.setContent(content);
                doc.setMetadata("{\"type\":\"product\",\"id\":" + p.getId() + "}");
                doc.setEmbedding(emb);
                vectorStore.upsert(doc);
            }

            // Index categories
            for (Category c : categoryRepo.findAll()) {
                String content = buildCategoryContent(c);
                float[] emb = embeddingService.embedText(content);
                KnowledgeDocument doc = new KnowledgeDocument();
                doc.setId("category:" + c.getId());
                doc.setTitle(c.getName());
                doc.setContent(content);
                doc.setMetadata("{\"type\":\"category\",\"id\":" + c.getId() + "}");
                doc.setEmbedding(emb);
                vectorStore.upsert(doc);
            }

            // Optionally, index site-level info
            KnowledgeDocument info = new KnowledgeDocument();
            info.setId("site:info");
            info.setTitle("Company Info");
            info.setContent("ecom.com is your one-stop shop... contact support@ecom.com ... phone +91 ...");
            info.setMetadata("{\"type\":\"siteinfo\"}");
            info.setEmbedding(embeddingService.embedText(info.getContent()));
            vectorStore.upsert(info);

            System.out.println("Indexing completed.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String buildProductContent(Product p) {
        StringBuilder sb = new StringBuilder();
        sb.append(p.getTitle()).append(". ");
        if (p.getDescription() != null) sb.append(p.getDescription()).append(". ");
        sb.append("Price: ").append(p.getPrice()).append(". ");
        // add category names or other fields as needed
        return sb.toString();
    }

    private String buildCategoryContent(Category c) {
        StringBuilder sb = new StringBuilder();
        sb.append(c.getName()).append(". ");
        if (c.getParent() != null) sb.append("Parent: ").append(c.getParent().getName()).append(". ");
        return sb.toString();
    }
}

