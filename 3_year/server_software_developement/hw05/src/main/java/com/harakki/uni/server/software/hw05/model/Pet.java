package com.harakki.uni.server.software.hw05.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "pet")
@SQLDelete(sql = "update pet set deleted = true where id=?")
@Where(clause = "deleted=false")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
/*
 * Стоит дополнительно использовать DTO (Data Transfer Object) PetDTO к сущности JPA, так как DTO решает проблемы с:
 * 1. безопасностью данных (позволит скрыть служебные поля, например, `deleted`и `version`)
 * 2. контролем над данными (позволяет трансформировать данные в формат, отличный от структуры БД)
 * 3. производительностью (DTO позволяет явно выбрать нужные поля, чтобы Hibernate не выполнял лишние ленивые загрузки)
 * 4. валидацией (аннотации валидации в сущности JPA могут конфликтовать с требованиями БД)
 * 5. версионированием API (изменение структуры сущности JPA ломает обратную совместимость API)
 * 6. защитой от переполнения (при использовании сущностей клиент может случайно изменить важное поле через JSON)
 */
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    /*
     * @NotNull Подразумевает, что объект (CharSequence, Collection, Map или Array) существует.
     * @NotEmpty Подразумевает, что объект (CharSequence, Collection, Map или Array) существует и он не пуст.
     * @NotBlank Подразумевает, что CharSequence существует и ее размер после выполнения trim больше 0.
     */
    @NotBlank
    private String name;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "pet_tag",
            joinColumns = @JoinColumn(name = "pet_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(nullable = false)
    private boolean deleted = false;

}
