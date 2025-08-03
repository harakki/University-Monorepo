package com.harakki.uni.server.software.hw07.service;

import com.harakki.uni.server.software.hw07.dto.OrderSearchCriteriaDto;
import com.harakki.uni.server.software.hw07.model.customer.Address;
import com.harakki.uni.server.software.hw07.model.customer.Customer;
import com.harakki.uni.server.software.hw07.model.order.Order;
import com.harakki.uni.server.software.hw07.model.order.payment.Cash;
import com.harakki.uni.server.software.hw07.repository.CustomerRepository;
import com.harakki.uni.server.software.hw07.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
@Transactional
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:latest");

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        customerRepository.deleteAll();

        Customer janeDoe = Customer.builder()
                .name("Jane Doe")
                .address(Address.builder()
                        .city("New Eridu")
                        .street("Lumina Sq.")
                        .zipcode("10001")
                        .build())
                .build();
        customerRepository.save(janeDoe);

        Order order1 = Order.builder()
                .customer(janeDoe)
                .status("Completed")
                .date(LocalDateTime.now().minusDays(1))
                .build();

        var cashPayment = new Cash();
        cashPayment.setAmount(100.0f);
        cashPayment.setCashTendered(120.0f);
        cashPayment.setOrder(order1);
        order1.setPayments(Collections.singletonList(cashPayment));
        orderRepository.save(order1);
    }

    @Test
    public void findOrdersByCityCriteria() {
        List<Order> orders = orderService.findOrdersByCriteria(OrderSearchCriteriaDto.builder()
                .city("New Eridu")
                .build());

        assertNotNull(orders);
        assertEquals(1, orders.size());
        Order order = orders.getFirst();
        assertEquals("Jane Doe", order.getCustomer().getName());
        assertEquals("Completed", order.getStatus());
        assertEquals("New Eridu", order.getCustomer().getAddress().getCity());
    }

    @Test
    public void findOrdersByStatusCriteria() {
        List<Order> orders = orderService.findOrdersByCriteria(OrderSearchCriteriaDto.builder()
                .orderStatus("Completed")
                .build());

        assertNotNull(orders);
        assertFalse(orders.isEmpty());
        assertEquals("Completed", orders.getFirst().getStatus());
    }

    @Test
    public void findOrdersByPaymentTypeCriteria() {
        List<Order> orders = orderService.findOrdersByCriteria(OrderSearchCriteriaDto.builder()
                .paymentType(Cash.class)
                .build());

        assertNotNull(orders);
        assertFalse(orders.isEmpty());
        boolean hasCash = orders.getFirst().getPayments()
                .stream().anyMatch(payment -> payment.getClass().equals(Cash.class));
        assertTrue(hasCash);
    }

    @Test
    public void findOrdersByDateRangeCriteria() {
        LocalDateTime start = LocalDateTime.now().minusDays(2);
        LocalDateTime end = LocalDateTime.now();
        List<Order> orders = orderService.findOrdersByCriteria(OrderSearchCriteriaDto.builder()
                .startDate(start)
                .endDate(end)
                .build());

        assertNotNull(orders);
        assertFalse(orders.isEmpty());
        assertTrue(orders.getFirst().getDate().isAfter(start) && orders.getFirst().getDate().isBefore(end));
    }

    @Test
    public void findOrdersByMultipleCriteria() {
        LocalDateTime start = LocalDateTime.now().minusDays(2);
        LocalDateTime end = LocalDateTime.now();
        OrderSearchCriteriaDto criteria = OrderSearchCriteriaDto.builder()
                .city("New Eridu")
                .customerName("Jane Doe")
                .orderStatus("Completed")
                .paymentType(Cash.class)
                .startDate(start)
                .endDate(end)
                .build();

        List<Order> orders = orderService.findOrdersByCriteria(criteria);

        assertNotNull(orders);
        assertEquals(1, orders.size());
        Order foundOrder = orders.getFirst();
        assertEquals("Jane Doe", foundOrder.getCustomer().getName());
        assertEquals("Completed", foundOrder.getStatus());
        assertEquals("New Eridu", foundOrder.getCustomer().getAddress().getCity());
        boolean hasCash = foundOrder.getPayments()
                .stream().anyMatch(payment -> payment.getClass().equals(Cash.class));
        assertTrue(hasCash);
    }

    @Test
    public void findOrdersNoCriteriaReturnsAll() {
        List<Order> orders = orderService.findOrdersByCriteria(OrderSearchCriteriaDto.builder().build());
        assertNotNull(orders);
        assertEquals(1, orders.size());
    }

}
