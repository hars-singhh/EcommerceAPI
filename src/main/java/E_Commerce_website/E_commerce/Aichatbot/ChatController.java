package E_Commerce_website.E_commerce.Aichatbot;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/ask")
    public ResponseEntity<?> ask(@RequestBody Map<String,String> body) {
        try {
            String q = body.get("question");
            if (q == null || q.isBlank()) return ResponseEntity.badRequest().body(Map.of("error","question required"));
            String ans = chatService.ask(q);
            return ResponseEntity.ok(Map.of("answer", ans));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "internal error"));
        }
    }
}

