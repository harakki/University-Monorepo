package com.harakki.uni.server.software.hw07.model.measurement;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class Quantity extends Measurement {

    private Integer value;

}
