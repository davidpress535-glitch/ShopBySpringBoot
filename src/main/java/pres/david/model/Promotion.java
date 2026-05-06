package pres.david.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "promotions")
@Getter
@Setter
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // Например, "Черная Пятница"

    // --- СТАВИМ БРОНЮ НА СКИДКУ ---
    @Min(value = 0, message = "Скидка не может быть отрицательной")
    @Max(value = 99, message = "Скидка не может быть 100% или больше")
    @Column(nullable = false)
    private Integer discountPercentage = 0; // По умолчанию скидка 0

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @OneToMany(mappedBy = "promotion")
    @JsonIgnore
    private List<Product> products;
}