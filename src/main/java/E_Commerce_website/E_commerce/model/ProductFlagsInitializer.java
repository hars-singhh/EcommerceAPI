package E_Commerce_website.E_commerce.model;

//Create a small initializer bean
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import E_Commerce_website.E_commerce.repository.ProductRepository;

@Component
@RequiredArgsConstructor
public class ProductFlagsInitializer implements ApplicationRunner {

 private final ProductRepository productRepository;

 @Override
 @Transactional
 public void run(ApplicationArguments args) {
     productRepository.setCodFalseWhereNull();
     productRepository.setReturnFalseWhereNull();
     productRepository.setReplacementFalseWhereNull();
     productRepository.setShippingFalseWhereNull();
 }
}

