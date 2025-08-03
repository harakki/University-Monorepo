package com.harakki.uni.server.software.cw02.controller;

import com.harakki.uni.server.software.cw02.model.Person;
import com.harakki.uni.server.software.cw02.service.PersonService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.InvalidParameterException;
import java.util.NoSuchElementException;

@RestController
@AllArgsConstructor
public class PersonController {

    private final PersonService personService;

    @GetMapping("/persons/{personId}")
    public ResponseEntity<Person> getPerson(@PathVariable("personId") Long personId) {
        try {
            var personOptional = personService.getPersonById(personId);
            if (personOptional.isPresent()) {
                return ResponseEntity.ok(personOptional.get());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (IndexOutOfBoundsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/persons")
    public ResponseEntity<Person> addPerson(@RequestBody Person person) {
        try {
            var createdPerson = personService.addPerson(person);
            return ResponseEntity.ok(createdPerson);
        } catch (InvalidParameterException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
