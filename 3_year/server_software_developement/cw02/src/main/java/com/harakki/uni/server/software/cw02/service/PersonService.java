package com.harakki.uni.server.software.cw02.service;

import com.harakki.uni.server.software.cw02.model.Person;
import com.harakki.uni.server.software.cw02.repository.PersonRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.InvalidParameterException;
import java.util.Optional;

@Service
@AllArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;

    public Person addPerson(Person person) {
        if (person.getName() == null) {
            throw new InvalidParameterException("Person's name is not specified");
        }
        return personRepository.save(person);
    }

    public Optional<Person> getPersonById(Long petId) {
        if (petId < 0) {
            throw new IndexOutOfBoundsException("Person's ID is negative");
        }
        return Optional.ofNullable(personRepository.findById(petId));
    }

    public void deletePerson(Long petId) {
        personRepository.delete(petId);
    }

}
