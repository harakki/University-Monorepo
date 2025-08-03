package com.harakki.uni.server.software.hw07.service;

import com.harakki.uni.server.software.hw07.dto.OrderSearchCriteriaDto;
import com.harakki.uni.server.software.hw07.model.order.Order;
import com.harakki.uni.server.software.hw07.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.harakki.uni.server.software.hw07.specification.OrderSpecifications.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public List<Order> findOrdersByCriteria(OrderSearchCriteriaDto criteria) {
        Specification<Order> spec = Specification.where(null);

        if (criteria.customerName() != null) {
            spec = spec.and(hasCustomerName(criteria.customerName()));
        }
        if (criteria.orderStatus() != null) {
            spec = spec.and(hasOrderStatus(criteria.orderStatus()));
        }
        if (criteria.paymentType() != null) {
            spec = spec.and(hasPaymentType(criteria.paymentType()));
        }
        if (criteria.city() != null) {
            spec = spec.and(hasDeliveryAddress(criteria.city()));
        }
        if (criteria.startDate() != null && criteria.endDate() != null) {
            spec = spec.and(createdBetween(criteria.startDate(), criteria.endDate()));
        }

        return orderRepository.findAll(spec);
    }

}
