package com.harakki.uni.server.software.hw04.controller;

import com.harakki.uni.server.software.hw04.model.Pet;
import com.harakki.uni.server.software.hw04.model.Status;
import com.harakki.uni.server.software.hw04.service.PetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.security.InvalidParameterException;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetControllerTest {

    @Mock
    private PetService petService;

    @InjectMocks
    private PetController petController;

    private Pet presto;

    @BeforeEach
    void setupTestData() {
        presto = new Pet();
        presto.setId(1L);
        presto.setName("Presto");
        presto.setStatus(Status.AVAILABLE);
    }

    // POST /pet tests

    @Test
    void testAddPetEndpoint_Returns200_WhenValid() {
        when(petService.addPet(any(Pet.class))).thenReturn(presto);
        ResponseEntity<Pet> response = petController.addPet(presto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Presto", response.getBody().getName());
    }

    @Test
    void testAddPetEndpoint_Returns400_WhenInvalidInput() {
        when(petService.addPet(any(Pet.class))).thenThrow(new InvalidParameterException());
        ResponseEntity<Pet> response = petController.addPet(new Pet());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testAddPetEndpoint_Returns422_WhenValidationException() {
        when(petService.addPet(any(Pet.class))).thenThrow(new NoSuchElementException());
        ResponseEntity<Pet> response = petController.addPet(presto);
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
    }

    @Test
    void testAddPetEndpoint_Returns500_WhenUnexpectedException() {
        when(petService.addPet(any(Pet.class))).thenThrow(new RuntimeException());
        ResponseEntity<Pet> response = petController.addPet(presto);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // PUT /pet tests

    @Test
    void testUpdatePetEndpoint_Returns200_WhenValid() {
        when(petService.updatePet(any(Pet.class))).thenReturn(presto);
        ResponseEntity<Pet> response = petController.updatePet(presto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testUpdatePetEndpoint_Returns400_WhenInvalidId() {
        when(petService.updatePet(any(Pet.class))).thenThrow(new IndexOutOfBoundsException());
        ResponseEntity<Pet> response = petController.updatePet(presto);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testUpdatePetEndpoint_Returns404_WhenPetNotFound() {
        when(petService.updatePet(any(Pet.class))).thenThrow(new NoSuchElementException());
        ResponseEntity<Pet> response = petController.updatePet(presto);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testUpdatePetEndpoint_Returns422_WhenValidationException() {
        when(petService.updatePet(any(Pet.class))).thenThrow(new InvalidParameterException());
        ResponseEntity<Pet> response = petController.updatePet(presto);
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
    }

    @Test
    void testUpdatePetEndpoint_Returns500_WhenUnexpectedException() {
        when(petService.updatePet(any(Pet.class))).thenThrow(new RuntimeException());
        ResponseEntity<Pet> response = petController.updatePet(presto);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // GET /pet/{petId} tests

    @Test
    void testGetPetEndpoint_Returns200_WhenFound() {
        when(petService.getPetById(1L)).thenReturn(Optional.of(presto));
        ResponseEntity<Pet> response = petController.getPet(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testGetPetEndpoint_Returns400_WhenInvalidId() {
        when(petService.getPetById(-1L)).thenThrow(new IndexOutOfBoundsException());
        ResponseEntity<Pet> response = petController.getPet(-1L);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testGetPetEndpoint_Returns404_WhenNotFound() {
        when(petService.getPetById(1L)).thenReturn(Optional.empty());
        ResponseEntity<Pet> response = petController.getPet(1L);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // DELETE /pet/{petId} tests

    @Test
    void testDeletePetEndpoint_Returns202_WhenPetExists() {
        when(petService.getPetById(1L)).thenReturn(Optional.of(presto));
        doNothing().when(petService).deletePet(1L);
        ResponseEntity<Void> response = petController.deletePet(1L);
        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
    }

    @Test
    void testDeletePetEndpoint_Returns400_WhenPetNotFound() {
        when(petService.getPetById(1L)).thenReturn(Optional.empty());
        ResponseEntity<Void> response = petController.deletePet(1L);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testDeletePetEndpoint_Returns500_WhenUnexpectedException() {
        when(petService.getPetById(1L)).thenThrow(new RuntimeException());
        ResponseEntity<Void> response = petController.deletePet(1L);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

}
