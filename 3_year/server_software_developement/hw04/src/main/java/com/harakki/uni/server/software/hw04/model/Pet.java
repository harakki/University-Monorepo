package com.harakki.uni.server.software.hw04.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@RequiredArgsConstructor
public class Pet {

    private Long id;

    private String name;

    private Category category;

    private Set<Tag> tags;

    private Status status;

}
