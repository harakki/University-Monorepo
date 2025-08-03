package com.harakki.uni.server.software.hw07.dto;

import com.harakki.uni.server.software.hw07.model.order.payment.Payment;
import lombok.Builder;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO for OrderSearchCriteria
 */
@Builder
public record OrderSearchCriteriaDto(

        String customerName,
        String orderStatus,
        Class<? extends Payment> paymentType,
        String city,
        LocalDateTime startDate,
        LocalDateTime endDate

) implements Serializable {
}
