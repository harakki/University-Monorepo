package com.harakki.uni.server.software.hw06.controller;

import com.harakki.uni.server.software.hw06.model.Comment;
import com.harakki.uni.server.software.hw06.repository.CommentRepository;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class CommentControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:latest");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CommentRepository commentRepository;

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DELETE FROM comments");
    }

    @Test
    void createComment_ShouldReturnCreatedResponse() throws Exception {
        String commentJson = """
                {
                    "text": "WHO IS THIS DIVA!?!?🙏💜",
                    "authorId": 1,
                    "postId": 1
                }
                """;

        mvc.perform(post("/api/v3/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(commentJson))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.text").value("WHO IS THIS DIVA!?!?🙏💜"))
                .andExpect(jsonPath("$.authorId").value(1))
                .andExpect(jsonPath("$.postId").value(1))
                .andExpect(jsonPath("$.createdAt").exists());

        List<Comment> comments = commentRepository.findAll();
        assertThat(comments).hasSize(1);
    }

    @Test
    @Transactional
    void getCommentsByPost_ShouldReturnCorrectData() throws Exception {
        commentRepository.saveAll(List.of(
                createTestComment(1L, 1L),
                createTestComment(1L, 5L),
                createTestComment(2L, 1L)
        ));

        mvc.perform(get("/api/v3/posts/1/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.meta.totalItems").value(2));
    }

    @Test
    @Transactional
    void getCommentById_ShouldReturnComment() throws Exception {
        Comment comment = commentRepository.save(createTestComment(1L, 1L));

        mvc.perform(get("/api/v3/comments/" + comment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(comment.getId()))
                .andExpect(jsonPath("$.text").value("Bark bark bark bark"))
                .andExpect(jsonPath("$.authorId").value(1))
                .andExpect(jsonPath("$.postId").value(1));
    }

    @Test
    void getCommentById_WhenNotExists_ShouldReturn404() throws Exception {
        mvc.perform(get("/api/v3/comments/1000"))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void getComments_WithPagination_ShouldReturnCorrectMeta() throws Exception {
        commentRepository.saveAll(List.of(
                createTestComment(1L, 1L),
                createTestComment(2L, 1L),
                createTestComment(3L, 1L)
        ));

        mvc.perform(get("/api/v3/comments?page=1&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.meta.currentPage").value(1))
                .andExpect(jsonPath("$.meta.pageSize").value(2))
                .andExpect(jsonPath("$.meta.totalPages").value(2))
                .andExpect(jsonPath("$.meta.totalItems").value(3));
    }

    @Test
    @Transactional
    void updateComment_ShouldModifyText() throws Exception {
        Comment comment = commentRepository.save(createTestComment(1L, 1L));
        String updateJson = """
                {
                    "text": "Бип, бип, бип... сам ты антиквариат! Мать твоя - антиквариат!"
                }
                """;

        mvc.perform(patch("/api/v3/comments/" + comment.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Бип, бип, бип... сам ты антиквариат! " +
                        "Мать твоя - антиквариат!"));

        Comment updated = commentRepository.findById(comment.getId()).orElseThrow();
        assertThat(updated.getText()).isEqualTo("Бип, бип, бип... сам ты антиквариат! Мать твоя - антиквариат!");
    }

    @Test
    @Transactional
    void deleteComment_ShouldRemoveFromDatabase() throws Exception {
        Comment comment = commentRepository.save(createTestComment(1L, 1L));

        mvc.perform(delete("/api/v3/comments/" + comment.getId()))
                .andExpect(status().isNoContent());

        assertThat(commentRepository.findById(comment.getId())).isEmpty();
    }

    @Test
    void createComment_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        String invalidJson = """
                {
                    "text": "",
                    "authorId": null,
                    "postId": null
                }
                """;

        mvc.perform(post("/api/v3/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    private Comment createTestComment(Long authorId, Long postId) {
        Comment comment = new Comment();
        comment.setText("Bark bark bark bark");
        comment.setAuthorId(authorId);
        comment.setPostId(postId);
        return comment;
    }

}
