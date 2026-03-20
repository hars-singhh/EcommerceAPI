package E_Commerce_website.E_commerce.Aichatbot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;

@Service
public class EmbeddingService {

    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    // Explicitly call the correct pipeline for embeddings
    private static final String EMBEDDING_URL =
        "https://router.huggingface.co/hf-inference/models/sentence-transformers/all-MiniLM-L6-v2/pipeline/feature-extraction";

    private static final String HF_API_TOKEN = System.getenv("HF_TOKEN");

    public float[] embedText(String text) throws Exception {

        // Minimal valid JSON body
        String payload = String.format("{\"inputs\": [\"%s\"]}", text.replace("\"", "\\\""));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(HF_API_TOKEN);

        HttpEntity<String> entity = new HttpEntity<>(payload, headers);
        ResponseEntity<String> response = rest.postForEntity(EMBEDDING_URL, entity, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Embedding request failed: "
                    + response.getStatusCode() + " - " + response.getBody());
        }

        // Expect double-nested array [[float, float, ...]]
        JsonNode root = mapper.readTree(response.getBody());
        if (!root.isArray() || root.size() == 0 || !root.get(0).isArray()) {
            throw new RuntimeException("Unexpected response: " + response.getBody());
        }

        JsonNode embeddingNode = root.get(0);
        float[] embedding = new float[embeddingNode.size()];
        for (int i = 0; i < embeddingNode.size(); i++) {
            embedding[i] = (float) embeddingNode.get(i).asDouble();
        }

        return embedding;
    }
}
