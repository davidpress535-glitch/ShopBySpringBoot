package pres.david.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter // ОЧЕНЬ ВАЖНО: Эта аннотация автоматически создаст setAppliedDiscount()
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    @JsonIgnore
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private int quantity;

    // --- НОВЫЕ ПОЛЯ ДЛЯ ИСТОРИИ ЦЕН ---

    // Базовая цена БЕЗ скидки на момент покупки
    private BigDecimal basePrice;

    private Integer appliedDiscount;

    // Финальная цена, которую реально заплатили (уже со скидкой)
    // Раньше у тебя это поле, возможно, называлось просто purchasedPrice
        private BigDecimal purchasedPrice;
}