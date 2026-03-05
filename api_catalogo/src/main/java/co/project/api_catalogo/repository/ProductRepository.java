package co.project.api_catalogo.repository;

import co.project.api_catalogo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
