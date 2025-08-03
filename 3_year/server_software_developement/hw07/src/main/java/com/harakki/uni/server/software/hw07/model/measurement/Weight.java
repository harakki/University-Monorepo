package com.harakki.uni.server.software.hw07.model.measurement;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class Weight extends Measurement {

    private BigDecimal value;

}
