package pres.david.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_sessions")
@Getter
@Setter
@NoArgsConstructor
public class UserSession {

    @Id
    private String token;

    private Long customerId;

    private LocalDateTime expiresAt;

    public UserSession(String token, Long customerId, LocalDateTime expiresAt) {
        this.token = token;
        this.customerId = customerId;
        this.expiresAt = expiresAt;
    }
}