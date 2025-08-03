package com.harakki.uni.server.software.hw07.model.customer;

import jakarta.persistence.Embeddable;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Address {

    private String city;

    private String street;

    private String zipcode;

}
