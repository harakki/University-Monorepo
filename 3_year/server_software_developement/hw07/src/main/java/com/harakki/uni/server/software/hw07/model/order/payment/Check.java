package com.harakki.uni.server.software.hw07.model.order.payment;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "check_payments")
public class Check extends Payment {

    private String name;

    private String bankId;

}
