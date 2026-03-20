package E_Commerce_website.E_commerce.Aichatbot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class VectorStoreService {
    private final VectorRepository vectorRepo;
    private final ObjectMapper mapper = new ObjectMapper();

    public VectorStoreService(VectorRepository vectorRepo) {
        this.vectorRepo = vectorRepo;
    }

    public void upsert(KnowledgeDocument doc) throws Exception {
        VectorEntity e = new VectorEntity();
        e.setId(doc.getId());
        e.setTitle(doc.getTitle());
        e.setContent(doc.getContent());
        e.setMetadata(doc.getMetadata());
        e.setEmbeddingJson(mapper.writeValueAsString(doc.getEmbedding()));
        vectorRepo.save(e);
    }

    public List<KnowledgeDocument> findAll() throws Exception {
        List<VectorEntity> all = vectorRepo.findAll();
        List<KnowledgeDocument> out = new ArrayList<>();
        for (VectorEntity e : all) {
            KnowledgeDocument k = new KnowledgeDocument();
            k.setId(e.getId());
            k.setTitle(e.getTitle());
            k.setContent(e.getContent());
            k.setMetadata(e.getMetadata());
            float[] emb = mapper.readValue(e.getEmbeddingJson(), float[].class);
            k.setEmbedding(emb);
            out.add(k);
        }
        return out;
    }

    // simple kNN by cosine similarity
    public List<ScoredDocument> query(float[] queryEmbedding, int k) throws Exception {
        List<ScoredDocument> scores = new ArrayList<>();
        for (KnowledgeDocument doc : findAll()) {
            double sim = cosineSimilarity(queryEmbedding, doc.getEmbedding());
            scores.add(new ScoredDocument(doc, sim));
        }
        return scores.stream()
                .sorted(Comparator.comparingDouble(ScoredDocument::getScore).reversed())
                .limit(k)
                .collect(Collectors.toList());
    }

    private double cosineSimilarity(float[] a, float[] b) {
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return dot / (Math.sqrt(na) * Math.sqrt(nb) + 1e-10);
    }

    public static class ScoredDocument {
        private KnowledgeDocument doc;
        private double score;
        public ScoredDocument(KnowledgeDocument doc, double score){this.doc=doc;this.score=score;}
        public KnowledgeDocument getDoc(){return doc;}
        public double getScore(){return score;}
    }
}

