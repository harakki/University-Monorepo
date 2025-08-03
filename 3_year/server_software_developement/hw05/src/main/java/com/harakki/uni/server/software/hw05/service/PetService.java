package com.harakki.uni.server.software.hw05.service;

import com.harakki.uni.server.software.hw05.model.Category;
import com.harakki.uni.server.software.hw05.model.Pet;
import com.harakki.uni.server.software.hw05.model.Status;
import com.harakki.uni.server.software.hw05.model.Tag;
import com.harakki.uni.server.software.hw05.repository.CategoryRepository;
import com.harakki.uni.server.software.hw05.repository.PetRepository;
import com.harakki.uni.server.software.hw05.repository.TagRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.InvalidParameterException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
@AllArgsConstructor
public class PetService {

    private final PetRepository petRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    private static boolean areValidStatus(Status status) {
        return status != null && Arrays.asList(Status.values()).contains(status);
    }

    @Transactional
    public Pet addPet(Pet pet) {
        // Можно для проверки также использовать
        // Assert.notNull(pet, "pet must not be null");
        if (pet.getName() == null) {
            throw new InvalidParameterException("Pet name is not specified");
        }
        if (!areValidStatus(pet.getStatus())) {
            throw new NoSuchElementException("One or more tags are not correct");
        }
        processCategory(pet, pet.getCategory());
        processTags(pet, pet.getTags());
        return petRepository.save(pet);
    }

    @Transactional
    public Pet updatePet(Pet pet) {
        if (pet.getName() == null) {
            throw new InvalidParameterException("Pet name is not specified");
        }
        if (pet.getId() == null || pet.getId() < 0) {
            throw new IndexOutOfBoundsException("Pet id is not specified or invalid");
        }

        Pet existingPet = petRepository.findByIdAndDeletedFalse(pet.getId())
                .orElseThrow(() -> new NoSuchElementException("Pet not found"));

        existingPet.setName(pet.getName());
        existingPet.setStatus(pet.getStatus());
        processCategory(existingPet, pet.getCategory());
        processTags(existingPet, pet.getTags());
        return petRepository.save(existingPet);
    }

    @Transactional
    public void deletePet(Long petId) {
        petRepository.deleteById(petId);
    }

    public Pet getPetById(Long petId) {
        if (petId <= 0) {
            throw new IndexOutOfBoundsException("Pet id is negative");
        }
        return petRepository.findByIdAndDeletedFalse(petId)
                .orElseThrow(() -> new NoSuchElementException("Pet not found"));
    }

    private void processCategory(Pet targetPet, Category sourceCategory) {
        if (sourceCategory != null) {
            Category category = categoryRepository.findByName(sourceCategory.getName())
                    .orElseGet(() -> categoryRepository.save(sourceCategory));
            targetPet.setCategory(category);
        } else {
            targetPet.setCategory(null);
        }
    }

    private void processTags(Pet targetPet, Set<Tag> sourceTags) {
        Set<Tag> managedTags = new HashSet<>();
        for (Tag tag : sourceTags) {
            Tag managedTag = tagRepository.findByName(tag.getName())
                    .orElseGet(() -> tagRepository.save(tag));
            managedTags.add(managedTag);
        }
        targetPet.setTags(managedTags);
    }

}
