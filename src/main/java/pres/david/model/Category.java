package pres.david.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Для категорий можно использовать обычный Integer ID
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    // Опционально: список всех товаров в этой категории
    // mappedBy указывает на имя поля "category" в классе Product
    @OneToMany(mappedBy = "category")
    @JsonIgnore
    private List<Product> products;

    public Category(String name) {
        this.name = name;
    }
}