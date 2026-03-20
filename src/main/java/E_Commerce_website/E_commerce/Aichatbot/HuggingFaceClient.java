package E_Commerce_website.E_commerce.Aichatbot;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class HuggingFaceClient {

	private static final String HF_API_URL =
		    "https://router.huggingface.co/hf-inference/models/meta-llama/Llama-3.1-8B-Instruct";
    private static final String HF_API_TOKEN = System.getenv("HF_TOKEN"); // your Hugging Face token

    
    private static final RestTemplate restTemplate = new RestTemplate();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String queryChatbot(String question) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(HF_API_TOKEN);

        // Create the input JSON payload
        String payload = String.format("{\"inputs\":\"%s\"}", question.replace("\"", "\\\""));

        HttpEntity<String> entity = new HttpEntity<>(payload, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(HF_API_URL, entity, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("API call failed: " + response.getStatusCode() + " - " + response.getBody());
        }

        // Parse the JSON response to extract generated text
        JsonNode root = objectMapper.readTree(response.getBody());
        // The exact field depends on the model response format
        // For many generation models, response looks like: [{"generated_text":"Answer here"}]
        if (root.isArray() && root.size() > 0 && root.get(0).has("generated_text")) {
            return root.get(0).get("generated_text").asText();
        } else {
            throw new RuntimeException("Unexpected response format: " + response.getBody());
        }
    }
}

