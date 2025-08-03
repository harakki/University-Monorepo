package com.harakki.uni.server.software.hw04.controller;

import com.harakki.uni.server.software.hw04.model.Pet;
import com.harakki.uni.server.software.hw04.service.PetService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.InvalidParameterException;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v3")
@AllArgsConstructor
public class PetController {

    private final PetService petService;

    @PutMapping("/pet")
    public ResponseEntity<Pet> updatePet(@RequestBody Pet pet) {
        try {
            var updatedPet = petService.updatePet(pet);
            return ResponseEntity.ok(updatedPet);
        } catch (IndexOutOfBoundsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (InvalidParameterException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/pet")
    public ResponseEntity<Pet> addPet(@RequestBody Pet pet) {
        try {
            var createdPet = petService.addPet(pet);
            return ResponseEntity.ok(createdPet);
        } catch (InvalidParameterException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<Pet> getPet(@PathVariable("petId") Long petId) {
        try {
            var petOptional = petService.getPetById(petId);
            if (petOptional.isPresent()) {
                return ResponseEntity.ok(petOptional.get());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (IndexOutOfBoundsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/pet/{petId}")
    public ResponseEntity<Void> deletePet(@PathVariable("petId") Long petId) {
        try {
            var petOptional = petService.getPetById(petId);
            if (petOptional.isPresent()) {
                petService.deletePet(petOptional.get().getId());
                return ResponseEntity.status(HttpStatus.ACCEPTED).build();
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
