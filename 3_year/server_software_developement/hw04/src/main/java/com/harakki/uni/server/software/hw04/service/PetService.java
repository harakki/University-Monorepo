package com.harakki.uni.server.software.hw04.service;

import com.harakki.uni.server.software.hw04.model.Pet;
import com.harakki.uni.server.software.hw04.model.Status;
import com.harakki.uni.server.software.hw04.repository.PetRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.InvalidParameterException;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@AllArgsConstructor
public class PetService {

    private final PetRepository petRepository;

    private static boolean areValidStatus(Status status) {
        return status != null && Arrays.asList(Status.values()).contains(status);
    }

    public Pet addPet(Pet pet) {
        if (pet.getName() == null) {
            throw new InvalidParameterException("Pet name is not specified");
        }
        if (!areValidStatus(pet.getStatus())) {
            throw new NoSuchElementException("One or more tags are not correct");
        }
        return petRepository.save(pet);
    }

    public Pet updatePet(Pet pet) {
        if (pet.getName() == null) {
            throw new InvalidParameterException("Pet name is not specified");
        }
        if (pet.getId() == null || pet.getId() < 0) {
            throw new IndexOutOfBoundsException("Pet id is not specified or invalid");
        }
        return petRepository.update(pet);
    }

    public Optional<Pet> getPetById(Long petId) {
        if (petId < 0) {
            throw new IndexOutOfBoundsException("Pet id is negative");
        }
        return Optional.ofNullable(petRepository.findById(petId));
    }

    public void deletePet(Long petId) {
        petRepository.delete(petId);
    }

}
