package pres.david.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
    @Table(name = "orders") // Это таблица "Шапок" чеков
    @Getter
    @Setter
    public class Order {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID id; // Это номер твоего чека (например, № 0001)

        @Column(nullable = false)
        private LocalDateTime orderDate = LocalDateTime.now(); // Дата и время пробития чека

        // Кто покупатель?
        @ManyToOne
        @JoinColumn(name = "customer_id", nullable = false) // ВАЖНО: nullable = false
        @JsonIgnore
        private Customer customer;

        // Список покупок внутри этого чека!
        // mappedBy = "order" значит, что связь управляется в классе OrderItem
        @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
        private List<OrderItem> items = new ArrayList<>();

        // В Спринге итоговую сумму часто даже не хранят в БД,
        // а вычисляют на лету, суммируя все items, чтобы не было ошибок
        public double getTotalAmount() {
            return items.stream()
                    .mapToDouble(orderItem -> orderItem.getPurchasedPrice().doubleValue() * orderItem.getQuantity())
                    .sum();
        }
    }

