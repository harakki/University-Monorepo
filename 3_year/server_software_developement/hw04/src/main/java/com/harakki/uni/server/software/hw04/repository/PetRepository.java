package com.harakki.uni.server.software.hw04.repository;

import com.harakki.uni.server.software.hw04.model.Pet;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PetRepository {

    private final Map<Long, Pet> petData = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong();

    public Pet save(@NonNull Pet pet) {
        if (pet.getId() != null && petData.containsKey(pet.getId())) {
            throw new IllegalArgumentException("Pet with id " + pet.getId() + " already exists");
        }
        pet.setId(idCounter.incrementAndGet());
        petData.put(pet.getId(), pet);
        return pet;
    }

    public Pet update(@NonNull Pet pet) {
        if (pet.getId() == null) {
            throw new IndexOutOfBoundsException("Pet id does not provided");
        }
        if (!petData.containsKey(pet.getId())) {
            throw new NoSuchElementException("Pet not found");
        }
        petData.put(pet.getId(), pet);
        return pet;
    }

    public Pet findById(Long petId) {
        return petData.get(petId);
    }

    public void delete(Long petId) {
        petData.remove(petId);
    }

}
