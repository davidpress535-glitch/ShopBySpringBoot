package pres.david.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import pres.david.model.Customer;

import java.util.Optional;
import java.util.UUID;

public interface    CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByUserName(String username);
    boolean existsByEmail(String email);
    Optional<Customer> findByEmail(String email);
    boolean existsByUserName(String userName);
}
