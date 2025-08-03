package com.harakki.uni.server.software.hw08.to.hw10.repository;

import com.harakki.uni.server.software.hw08.to.hw10.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByKeycloakSubjectId(UUID keycloakSubjectId);

}
