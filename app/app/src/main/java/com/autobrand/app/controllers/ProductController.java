package com.autobrand.app.controllers;

import com.autobrand.app.entities.Product;
import com.autobrand.app.repositories.ProductRepository;
import com.autobrand.app.services.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductService productService;

    public ProductController(ProductRepository productRepository, ProductService productService) {
        this.productRepository = productRepository;
        this.productService = productService;
    }

    @GetMapping("/getAll")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @PutMapping("update/{productId}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long productId, @RequestBody Product updatedProduct) {
        Optional<Product> existingProduct = productRepository.findById(productId);

        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();
            product.setProductPrice(updatedProduct.getProductPrice());
            product.setProductDescription(updatedProduct.getProductDescription());
            product.setPictureURL(updatedProduct.getPictureURL());

            try {
                double exchangeRate = productService.fetchExchangeRate();
                String productPriceRON = productService.convertUSDtoRON(updatedProduct.getProductPrice(), exchangeRate);
                product.setProductPriceRON(productPriceRON);
            } catch (Exception e) {
                System.err.println("Error updating RON price: " + e.getMessage());
                product.setProductPriceRON("N/A");
            }

            productRepository.save(product);
            return ResponseEntity.ok(product);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("delete/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long productId) {
        if (productRepository.existsById(productId)) {
            productRepository.deleteById(productId);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}