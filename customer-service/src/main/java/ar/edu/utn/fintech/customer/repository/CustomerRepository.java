package ar.edu.utn.fintech.customer.repository;

import ar.edu.utn.fintech.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CustomerRepository extends JpaRepository<Customer, Long> {}
