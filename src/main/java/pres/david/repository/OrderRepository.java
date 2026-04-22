package pres.david.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pres.david.model.Order;

import java.util.UUID;

@Repository // <--- Оставляем ТОЛЬКО это
public interface OrderRepository extends JpaRepository<Order, UUID> {
}