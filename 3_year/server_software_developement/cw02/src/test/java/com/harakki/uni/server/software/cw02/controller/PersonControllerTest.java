package com.harakki.uni.server.software.cw02.controller;

import com.harakki.uni.server.software.cw02.model.Person;
import com.harakki.uni.server.software.cw02.service.PersonService;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonControllerTest {

    @Mock
    private PersonService personService;

    @InjectMocks
    private PersonController personController;

    private Person presto;

    @BeforeEach
    void setupTestData() {
        presto = new Person(1L, "Presto", 20);
    }

    // GET /persons/{personId} tests

    @Test
    void testGetPetEndpoint_Returns200_WhenFound() {
        when(personService.getPersonById(1L)).thenReturn(Optional.of(presto));
        ResponseEntity<Person> response = personController.getPerson(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testGetPetEndpoint_Returns400_WhenInvalidId() {
        when(personService.getPersonById(-1L)).thenThrow(new IndexOutOfBoundsException());
        ResponseEntity<Person> response = personController.getPerson(-1L);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testGetPetEndpoint_Returns404_WhenNotFound() {
        when(personService.getPersonById(1L)).thenReturn(Optional.empty());
        ResponseEntity<Person> response = personController.getPerson(1L);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // POST /persons tests

    @Test
    void testAddPetEndpoint_Returns200_WhenValid() {
        when(personService.addPerson(any(Person.class))).thenReturn(presto);
        ResponseEntity<Person> response = personController.addPerson(presto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Presto", response.getBody().getName());
    }

    @Test
    void testAddPetEndpoint_Returns400_WhenInvalidInput() {
        when(personService.addPerson(any(Person.class))).thenThrow(new InvalidParameterException());
        ResponseEntity<Person> response = personController.addPerson(new Person());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testAddPetEndpoint_Returns422_WhenValidationException() {
        when(personService.addPerson(any(Person.class))).thenThrow(new NoSuchElementException());
        ResponseEntity<Person> response = personController.addPerson(presto);
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
    }

    @Test
    void testAddPetEndpoint_Returns500_WhenUnexpectedException() {
        when(personService.addPerson(any(Person.class))).thenThrow(new RuntimeException());
        ResponseEntity<Person> response = personController.addPerson(presto);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

}
