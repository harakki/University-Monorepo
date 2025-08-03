package com.harakki.uni.server.software.hw04.service;

import com.harakki.uni.server.software.hw04.model.Pet;
import com.harakki.uni.server.software.hw04.model.Status;
import com.harakki.uni.server.software.hw04.repository.PetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.InvalidParameterException;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock
    private PetRepository petRepository;

    @InjectMocks
    private PetService petService;

    private Pet presto;

    @BeforeEach
    void setUp() {
        presto = new Pet();
        presto.setId(1L);
        presto.setName("Presto");
        presto.setStatus(Status.AVAILABLE);
    }

    @Test
    void testAddPetWithValidData_ReturnsPresto() {
        when(petRepository.save(any(Pet.class))).thenReturn(presto);
        Pet result = petService.addPet(presto);
        assertNotNull(result);
        assertEquals("Presto", result.getName());
        assertEquals("available", result.getStatus().toString());
    }

    @Test
    void testAddPetWithNullName_ThrowsInvalidParameterException() {
        Pet invalidPet = new Pet();
        invalidPet.setStatus(Status.AVAILABLE);
        assertThrows(InvalidParameterException.class, () -> petService.addPet(invalidPet));
    }

    @Test
    void testAddPetWithNullStatus_ThrowsNullPointerException() {
        Pet invalidPet = new Pet();
        invalidPet.setName("Presto");
        assertThrows(NoSuchElementException.class, () -> petService.addPet(invalidPet));
    }

    // PUT /pet tests

    @Test
    void testUpdatePetWithValidData_ReturnsPresto() {
        when(petRepository.update(any(Pet.class))).thenReturn(presto);
        Pet result = petService.updatePet(presto);
        assertNotNull(result);
        assertEquals("Presto", result.getName());
    }

    @Test
    void testUpdatePetWithNullId_ThrowsIndexOutOfBoundsException() {
        Pet invalidPet = new Pet();
        invalidPet.setName("Presto");
        invalidPet.setStatus(Status.AVAILABLE);
        assertThrows(IndexOutOfBoundsException.class, () -> petService.updatePet(invalidPet));
    }

    @Test
    void testUpdatePetNotFound_ThrowsNoSuchElementException() {
        when(petRepository.update(any(Pet.class))).thenThrow(new NoSuchElementException());
        assertThrows(NoSuchElementException.class, () -> petService.updatePet(presto));
    }

    // GET /pet/{petId} tests

    @Test
    void testGetPetByIdWithValidId_ReturnsPresto() {
        when(petRepository.findById(1L)).thenReturn(presto);
        Optional<Pet> result = petService.getPetById(1L);
        assertTrue(result.isPresent());
        assertEquals("Presto", result.get().getName());
    }

    @Test
    void testGetPetByIdWithNegativeId_ThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> petService.getPetById(-5L));
    }

    // DELETE /pet/{petId} tests

    @Test
    void testDeletePet_CompletesSuccessfully() {
        doNothing().when(petRepository).delete(1L);
        assertDoesNotThrow(() -> petService.deletePet(1L));
    }

}
