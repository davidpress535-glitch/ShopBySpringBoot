package pres.david.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false,unique = true)
    private String userName;

    @Enumerated(EnumType.STRING)
        private Role role;

    @Column(nullable = false, unique = true)
    private String email;

    // История заказов: Один Покупатель -> Много Заказов
    // mappedBy = "customer" — значит в классе Order должно быть поле "customer"
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    private List<Order> orders = new ArrayList<>();

    // Вспомогательный метод для получения последнего чека
    public Order getLastOrder() {
        if (orders.isEmpty()) return null;
        return orders.get(orders.size() - 1); // Берем последний элемент списка
    }
}