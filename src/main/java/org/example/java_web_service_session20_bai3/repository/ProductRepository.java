package org.example.java_web_service_session20_bai3.repository;

import org.example.java_web_service_session20_bai3.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
