package com.harakki.uni.server.software.hw05.controller;

import com.harakki.uni.server.software.hw05.model.Pet;
import com.harakki.uni.server.software.hw05.service.PetService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.InvalidParameterException;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v3")
@AllArgsConstructor
/*
 * Исключения (кастомные) стоит обрабатывать в отдельном классе
 * @ControllerAdvice
 * public class GlobalExceptionHandler {
 *     @ExceptionHandler(SpecificException.class)
 *     public ResponseEntity<ApiError> handleValidationExceptions(SpecificException e);
 * }
 */
public class PetController {

    private final PetService petService;

    @PutMapping("/pet")
    /*
     * Стоит использовать аннотацию валидации, которая
     * 1. проверяет поля объекта на соответствие заданным ограничениям
     * 2. работает с аннотациями валидации (@NotBlank(message = "..."), @Size(...), ...)
     * 3. выбрасывает MethodArgumentNotValidException в случае ошибок
     */
    public ResponseEntity<Pet> updatePet(/* @Valid */ @RequestBody Pet pet) {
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
            var pet = petService.getPetById(petId);
            return ResponseEntity.ok(pet);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IndexOutOfBoundsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/pet/{petId}")
    public ResponseEntity<Void> deletePet(@PathVariable("petId") Long petId) {
        try {
            var pet = petService.getPetById(petId);
            petService.deletePet(pet.getId());
            return ResponseEntity.status(HttpStatus.ACCEPTED).build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
