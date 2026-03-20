package E_Commerce_website.E_commerce;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

import E_Commerce_website.E_commerce.Aichatbot.EmbeddingService;

@SpringBootApplication
@EnableScheduling
public class ECommerceApplication {

    public static void main(String[] args) throws Exception {
        ConfigurableApplicationContext ctx = SpringApplication.run(ECommerceApplication.class, args);
     
        System.out.println("*****************");
        System.out.println(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("admin123"));

      
    }
}
