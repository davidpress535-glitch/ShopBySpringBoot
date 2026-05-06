package pres.david.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pres.david.model.*;
import pres.david.repository.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public void createOrder(Long customerId, Map<UUID, Integer> cart) {

        Customer buyer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer with ID " + customerId + " not found"));

        Order myOrder = new Order();
        myOrder.setCustomer(buyer);
        orderRepository.save(myOrder);

        for (Map.Entry<UUID, Integer> entry : cart.entrySet()) {
            UUID productId = entry.getKey();
            int quantity = entry.getValue();

            Product productOnShelf = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (productOnShelf.getStockQuantity() < quantity) {
                throw new RuntimeException("Not enough stock for product: " + productOnShelf.getProductName());
            }

            OrderItem item = new OrderItem();
            item.setOrder(myOrder);
            item.setProduct(productOnShelf);
            item.setQuantity(quantity);

            BigDecimal basePrice = productOnShelf.getProductPrice();
            item.setBasePrice(basePrice);
            item.setAppliedDiscount(0);

            BigDecimal finalPrice = basePrice;

            if (productOnShelf.getPromotion() != null) {
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime start = productOnShelf.getPromotion().getStartDate();
                LocalDateTime end = productOnShelf.getPromotion().getEndDate();

                if (now.isAfter(start) && now.isBefore(end)) {
                    Integer discount = productOnShelf.getPromotion().getDiscountPercentage();
                    item.setAppliedDiscount(discount);

                    BigDecimal discountAmount = finalPrice
                            .multiply(BigDecimal.valueOf(discount))
                            .divide(BigDecimal.valueOf(100));
                    finalPrice = finalPrice.subtract(discountAmount);
                }
            }

            item.setPurchasedPrice(finalPrice);
            orderItemRepository.save(item);

            int remainingQuantity = productOnShelf.getStockQuantity() - quantity;
            productOnShelf.setStockQuantity(remainingQuantity);

            if (remainingQuantity == 0) {
                productOnShelf.setStatus(ProductStatus.OUT_OF_STOCK);
            }
            productRepository.save(productOnShelf);
        }
    }

    // Method to retrieve history from DB
    public List<Order> getOrderHistory(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
}