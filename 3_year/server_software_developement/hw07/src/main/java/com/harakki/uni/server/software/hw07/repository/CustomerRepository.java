package com.harakki.uni.server.software.hw07.repository;

import com.harakki.uni.server.software.hw07.model.customer.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}