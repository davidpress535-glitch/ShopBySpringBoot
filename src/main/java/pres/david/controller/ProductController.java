package pres.david.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pres.david.LinkToNegrok;
import pres.david.model.Customer;
import pres.david.model.Product;
import pres.david.model.UserSession;
import pres.david.repository.CustomerRepository;
import pres.david.repository.ProductRepository;
import pres.david.repository.SessionRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(
        // Здесь указываешь адрес, по которому друг открывает твой React
        origins = {"http://localhost:5173/","http://localhost:3000", LinkToNegrok.Mylink,LinkToNegrok.LinkToWebShop},
        allowCredentials = "true", // КРИТИЧНО для куки AUTH_TOKEN
        allowedHeaders = "*",
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS}
)
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

    // 1. ДОБАВИЛИ НЕДОСТАЮЩИЕ РЕПОЗИТОРИИ:
    private final SessionRepository sessionRepository;
    private final CustomerRepository customerRepository;

    // ==========================================
    // GET: Get all products
    // ==========================================
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // ==========================================
    // POST: Create a new product
    // ==========================================
    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productRepository.save(product);
    }

    // ==========================================
    // GET: Get products by category
    // ==========================================
    @GetMapping("/category/{categoryId}")
    public List<Product> getProductsByCategory(@PathVariable Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    // ==========================================
    // PUT: Update product (ADMIN ONLY)
    // ==========================================
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable UUID id,
            @RequestBody Product productDetails,
            // 1. Find our secret cookie
            @CookieValue(value = "AUTH_TOKEN", required = false) String token) {

        // 2. FACE CONTROL: Is there a ticket?
        if (token == null) {
            return ResponseEntity.status(401).body("Unauthorized! Please log in.");
        }

        // 3. Find session in DB
        UserSession session = sessionRepository.findById(token).orElse(null);
        if (session == null) {
            return ResponseEntity.status(401).body("Invalid token! Please log in again.");
        }
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            // Токен протух. Можно сразу удалить его из базы, чтобы не копился мусор
            sessionRepository.delete(session);
            return ResponseEntity.status(401).body("Token is expired! Please log in again.");
        }

        // 4. GET USER AND CHECK ROLE
        Customer currentUser = customerRepository.findById(session.getCustomerId()).orElse(null);
        if (currentUser == null || !"ADMIN".equals(currentUser.getRole())) {
            return ResponseEntity.status(403).body("Forbidden! Only administrators can update products.");
        }

        // 5. IF ADMIN — ALLOW UPDATE
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product by ID " + id + " not found"));

        existingProduct.setProductName(productDetails.getProductName());
        existingProduct.setDescription(productDetails.getDescription());
        existingProduct.setProductPrice(productDetails.getProductPrice());
        existingProduct.setStockQuantity(productDetails.getStockQuantity());
        existingProduct.setImageUrl(productDetails.getImageUrl());
        existingProduct.setStatus(productDetails.getStatus());

        productRepository.save(existingProduct);

        return ResponseEntity.ok(existingProduct);
    }
}