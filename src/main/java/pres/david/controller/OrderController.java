package pres.david.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pres.david.model.Order;
import pres.david.model.UserSession;
import pres.david.repository.SessionRepository;
import pres.david.service.OrderService;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final SessionRepository sessionRepository;

    // ==========================================
    // POST-запрос: Оформить заказ (Корзина)
    // ==========================================
    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestBody Map<UUID, Integer> cart,
            @CookieValue(value = "AUTH_TOKEN", required = false) String token) {

        // 1. Проверяем наличие куки
        if (token == null) {
            return ResponseEntity.status(401).body("Unauthorized! No token provided.");
        }

        // 2. Ищем сессию в базе
        UserSession session = sessionRepository.findById(token).orElse(null);

        // 3. Проверяем валидность сессии
        if (session == null) {
            return ResponseEntity.status(401).body("Token is invalid or expired! Please log in again.");
        }

        // 4. Достаем ID пользователя из сессии
        Long customerId = session.getCustomerId();

        try {
            orderService.createOrder(customerId, cart);
            return ResponseEntity.ok("Order created successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ==========================================
    // GET-запрос: Получить историю заказов
    // ==========================================
    @GetMapping("/history/{customerId}")
    public ResponseEntity<?> getOrderHistory(
            @PathVariable Long customerId,
            @CookieValue(value = "AUTH_TOKEN", required = false) String token) {

        if (token == null) {
            return ResponseEntity.status(401).body("Unauthorized! No token provided.");
        }

        UserSession session = sessionRepository.findById(token).orElse(null);

        if (session == null) {
            return ResponseEntity.status(401).body("Token is invalid or expired! Please log in again.");
        }

        if (!customerId.equals(session.getCustomerId())) {
            return ResponseEntity.status(403).body("Forbidden! You cannot access orders of another user.");
        }

        List<Order> history = orderService.getOrderHistory(customerId);
        return ResponseEntity.ok(history);
    }
}