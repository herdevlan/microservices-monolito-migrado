
package bo.edu.ucb.warehouse.repository;

import bo.edu.ucb.warehouse.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Integer> {}
