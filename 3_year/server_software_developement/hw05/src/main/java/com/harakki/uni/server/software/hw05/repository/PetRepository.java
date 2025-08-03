package com.harakki.uni.server.software.hw05.repository;

import com.harakki.uni.server.software.hw05.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// JpaRepository предоставляет расширение методов CrudRepository (Create, Read, Update, Delete), добавляя пагинацию и
// сортировку, методы для пакетных операций, а также методы, связанные с управлением контекстом персистенции.

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {

    Optional<Pet> findByIdAndDeletedFalse(Long id);

}
