package com.harakki.uni.server.software.cw04.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "cars")
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    private String manufacturer;

    private float velocity;

    private int kmRun;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private Person owner;

}
