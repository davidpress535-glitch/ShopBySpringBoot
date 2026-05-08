package pres.david.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pres.david.LinkToNegrok;
import pres.david.model.*;
import pres.david.repository.CustomerRepository;
import pres.david.repository.SessionRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(
        // Здесь указываешь адрес, по которому друг открывает твой React
        origins = {"http://localhost:5173/", "http://localhost:3000", LinkToNegrok.Mylink,LinkToNegrok.LinkToWebShop},
        allowCredentials = "true", // КРИТИЧНО для куки AUTH_TOKEN
        allowedHeaders = "*",
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS}
)
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerRepository userRepository;
    private final SessionRepository sessionRepository;

    // ==========================================
    //  REGISTRATION
    // ==========================================
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody Customer user) {

        if (user.getPassword() == null || user.getPassword().length() <= 4) {
            return ResponseEntity.badRequest().body("pass should have more then 4 chars");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body("this email already exists");
        }

        if (userRepository.existsByUserName(user.getUserName())) {
            return ResponseEntity.badRequest().body("this username is already taken");
        }
        user.setRole(Role.USER);

        Customer savedUser = userRepository.save(user);
        return ResponseEntity.ok(savedUser);
    }


    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody Customer loginRequest, HttpServletResponse response) {

        Customer user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("email not found"));

        if (!user.getPassword().equals(loginRequest.getPassword())) {
            return ResponseEntity.status(401).body("incorrect password");
        }

        // 1. Generate Token
        String rawToken = UUID.randomUUID().toString();

        // 2. Save session to DB
        UserSession newSession = new UserSession(rawToken, user.getId(), LocalDateTime.now().plusDays(7));
        sessionRepository.save(newSession);

        // 3. Create Cookie
        Cookie authCookie = new Cookie("AUTH_TOKEN", rawToken);
        authCookie.setHttpOnly(true);
        authCookie.setPath("/");
        authCookie.setMaxAge(7 * 24 * 60 * 60);

        // 4. Attach cookie to the response
        response.addCookie(authCookie);

        // 5. Return orders as we wanted!
        List<Order> history = user.getOrders();
        return ResponseEntity.ok(history);
    }
    @GetMapping("/getCustomers")
    public List<Customer> getAllCategories() {
        return userRepository.findAll();
    }
}