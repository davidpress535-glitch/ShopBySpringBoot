package pres.david.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String productName;
    private BigDecimal productPrice;
    private int stockQuantity;

    @Column(length = 2000)
    private String imageUrl;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductStatus status;

    // 2. Добавляем связь с Категорией
    @ManyToOne // Много товаров относятся к Одной категории
    @JoinColumn(name = "category_id") // Имя колонки с внешним ключом (Foreign Key) в БД
    private Category category;

    @ManyToOne
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;

    public Product(String productName, int stockQuantity, BigDecimal productPrice, String imageUrl, Category category, String description) {
        this.productName = productName;
        this.stockQuantity = stockQuantity;
        this.productPrice = productPrice;
        this.imageUrl = imageUrl;
        this.category = category;
        this.description = description;
    }
}