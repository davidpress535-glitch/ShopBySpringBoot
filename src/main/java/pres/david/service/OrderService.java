package pres.david.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pres.david.model.Order;
import pres.david.model.OrderItem;
import pres.david.model.Product;
import pres.david.model.ProductStatus; // Убедись, что импорт твоего Enum правильный
import pres.david.repository.OrderItemRepository;
import pres.david.repository.OrderRepository;
import pres.david.repository.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public void createOrder(Map<UUID, Integer> cart) {
        // 1. Создаем пустой Чек и сохраняем в базу, чтобы получить его UUID
        Order myOrder = new Order();
        orderRepository.save(myOrder);

        // 2. Перебираем корзину, которую прислал React
        for (Map.Entry<UUID, Integer> entry : cart.entrySet()) {
            UUID productId = entry.getKey();
            int quantity = entry.getValue();

            // 3. Достаем Товар с витрины
            Product productOnShelf = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Товар не найден"));

            // 4. ПРОВЕРКА СКЛАДА: Хватает ли товара?
            if (productOnShelf.getQuantity() < quantity) {
                // Если просят больше, чем есть — отменяем весь заказ
                throw new RuntimeException("Извините, товара " + productOnShelf.getProductName()  + " нет в нужном количестве.");
            }

            // 5. Создаем строчку для чека
            OrderItem item = new OrderItem();
            item.setOrder(myOrder);
            item.setProduct(productOnShelf);
            item.setQuantity(quantity);

            // ----------------------------------------------------
            // 6. ЛОГИКА ЦЕНООБРАЗОВАНИЯ И ИСТОРИИ (Слепок)
            BigDecimal basePrice = productOnShelf.getProductPrice();
            item.setBasePrice(basePrice); // Сохраняем базовую цену в историю
            item.setAppliedDiscount(0);   // По умолчанию скидки нет

            BigDecimal finalPrice = basePrice;

            // Проверяем, привязана ли к товару акция
            if (productOnShelf.getPromotion() != null) {
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime start = productOnShelf.getPromotion().getStartDate();
                LocalDateTime end = productOnShelf.getPromotion().getEndDate();

                // Если акция активна прямо сейчас (по времени)
                if (now.isAfter(start) && now.isBefore(end)) {
                    Integer discount = productOnShelf.getPromotion().getDiscountPercentage();
                    item.setAppliedDiscount(discount); // Сохраняем процент скидки в историю

                    // Математика: вычитаем процент скидки из цены
                    BigDecimal discountAmount = finalPrice
                            .multiply(BigDecimal.valueOf(discount))
                            .divide(BigDecimal.valueOf(100));
                    finalPrice = finalPrice.subtract(discountAmount);
                }
            }

            // Записываем финальную цену (со скидкой или без)
            item.setPurchasedPrice(finalPrice);
            // ----------------------------------------------------

            // 7. Сохраняем строчку чека в базу
            orderItemRepository.save(item);

            // 8. ОБНОВЛЕНИЕ СКЛАДА И СТАТУСА
            int remainingQuantity = productOnShelf.getQuantity() - quantity;
            productOnShelf.setQuantity(remainingQuantity);

            // Автоматически меняем статус, если полка опустела
            if (remainingQuantity == 0) {
                productOnShelf.setStatus(ProductStatus.OUT_OF_STOCK);
            }

            // Сохраняем обновленный товар обратно на витрину
            productRepository.save(productOnShelf);
        }
    }
}