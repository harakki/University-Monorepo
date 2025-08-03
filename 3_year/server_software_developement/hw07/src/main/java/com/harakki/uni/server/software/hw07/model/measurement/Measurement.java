package com.harakki.uni.server.software.hw07.model.measurement;

import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class Measurement {

    private String name;

    private String symbol;

}
