package pres.david.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pres.david.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}