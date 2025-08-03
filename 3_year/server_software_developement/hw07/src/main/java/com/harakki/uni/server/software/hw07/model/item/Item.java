package com.harakki.uni.server.software.hw07.model.item;

import com.harakki.uni.server.software.hw07.model.measurement.Weight;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Embedded
    private Weight shippingWeight;

    private String description;

}
