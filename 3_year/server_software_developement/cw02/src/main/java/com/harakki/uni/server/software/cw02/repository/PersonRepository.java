package com.harakki.uni.server.software.cw02.repository;

import com.harakki.uni.server.software.cw02.model.Person;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PersonRepository {

    private final Map<Long, Person> personData = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong();

    public Person save(@NonNull Person person) {
        if (person.getId() != null && personData.containsKey(person.getId())) {
            throw new IllegalArgumentException("Person with id " + person.getId() + " already exists");
        }
        person.setId(idCounter.incrementAndGet());
        personData.put(person.getId(), person);
        return person;
    }

    public Person findById(Long personId) {
        return personData.get(personId);
    }

    public void delete(Long personId) {
        personData.remove(personId);
    }

}
