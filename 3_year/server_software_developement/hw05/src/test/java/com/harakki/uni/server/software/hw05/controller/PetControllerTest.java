package com.harakki.uni.server.software.hw05.controller;

import com.harakki.uni.server.software.hw05.model.Category;
import com.harakki.uni.server.software.hw05.model.Pet;
import com.harakki.uni.server.software.hw05.model.Status;
import com.harakki.uni.server.software.hw05.model.Tag;
import com.harakki.uni.server.software.hw05.repository.CategoryRepository;
import com.harakki.uni.server.software.hw05.repository.PetRepository;
import com.harakki.uni.server.software.hw05.repository.TagRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class PetControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:latest");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TagRepository tagRepository;

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("delete from pet_tag");
        jdbcTemplate.execute("delete from pet");
        jdbcTemplate.execute("delete from tag");
        jdbcTemplate.execute("delete from category");
    }

    @Test
    void createPet_ShouldSaveAllDataCorrect(@Autowired MockMvc mvc) throws Exception {
        String presto = """
                {
                  "name": "Presto",
                  "category": { "name": "Dog" },
                  "tags": [
                    { "name": "orange" },
                    { "name": "sociable" },
                    { "name": "playful" }
                  ],
                  "status": "pending"
                }
                """;

        mvc.perform(post("/api/v3/pet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(presto))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Presto"))
                .andExpect(jsonPath("$.category.name").value("Dog"))
                .andExpect(jsonPath("$.tags.length()").value(3))
                .andExpect(jsonPath("$.status").exists());

        assertThat(categoryRepository.findByName("Dog")).isPresent();
        assertThat(tagRepository.findAll()).hasSize(3);
    }

    @Test
    @Transactional
    void getPet_ShouldReturnPetWithValidData(@Autowired MockMvc mvc) throws Exception {
        Pet presto = petRepository.save(createTestPet());

        mvc.perform(get("/api/v3/pet/" + presto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Presto"))
                .andExpect(jsonPath("$.category.name").value("Dog"))
                .andExpect(jsonPath("$.tags.length()").value(3))
                .andExpect(jsonPath("$.status").exists());
    }

    @Test
    void getPet_ShouldReturnBadRequest(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/api/v3/pet/-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPet_WhenNotExists_ShouldReturn404(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/api/v3/pet/1000"))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void deletePet_ShouldMarkAsDeleted(@Autowired MockMvc mvc) throws Exception {
        Pet presto = petRepository.save(createTestPet());

        mvc.perform(delete("/api/v3/pet/" + presto.getId()))
                .andExpect(status().isAccepted());

        assertThat(petRepository.findByIdAndDeletedFalse(presto.getId())).isEmpty();
    }

    @Test
    void deletePet_WhenNotExists_ShouldReturnBadRequest(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(delete("/api/v3/pet/1000"))
                .andExpect(status().isBadRequest());
    }

    private Pet createTestPet() {
        Category category = categoryRepository.save(new Category("Dog"));
        Set<Tag> tags = Set.of(
                tagRepository.save(new Tag("orange")),
                tagRepository.save(new Tag("sociable")),
                tagRepository.save(new Tag("playful"))
        );

        Pet pet = new Pet();
        pet.setName("Presto");
        pet.setCategory(category);
        pet.setTags(tags);
        pet.setStatus(Status.PENDING);

        return pet;
    }

}
