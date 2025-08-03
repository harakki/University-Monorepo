package com.harakki.uni.server.software.hw07.specification;

import com.harakki.uni.server.software.hw07.model.customer.Customer;
import com.harakki.uni.server.software.hw07.model.order.Order;
import com.harakki.uni.server.software.hw07.model.order.payment.Payment;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class OrderSpecifications {

    public static Specification<Order> hasCustomerName(String name) {
        return (root, query, builder) ->
                name != null
                        ? builder.equal(
                        builder.lower(root.get("customer").get("name")),
                        name.toLowerCase())
                        : null;
    }

    public static Specification<Order> hasOrderStatus(String status) {
        return (root, query, builder) ->
                status != null
                        ? builder.equal(root.get("status"), status)
                        : null;
    }

    public static Specification<Order> hasPaymentType(Class<? extends Payment> type) {
        return (root, query, builder) ->
                type != null
                        ? builder.equal(root.join("payments", JoinType.INNER).type(), type)
                        : null;
    }

    public static Specification<Order> hasDeliveryAddress(String city) {
        return (root, query, builder) -> {
            Join<Order, Customer> customer = root.join("customer", JoinType.INNER);
            return builder.equal(customer.get("address").get("city"), city);
        };
    }

    public static Specification<Order> createdBetween(LocalDateTime start, LocalDateTime end) {
        return (root, query, builder) ->
                (start != null && end != null)
                        ? builder.between(root.get("date"), start, end)
                        : null;
    }

}
