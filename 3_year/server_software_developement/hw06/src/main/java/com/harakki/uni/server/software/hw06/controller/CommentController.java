package com.harakki.uni.server.software.hw06.controller;

import com.harakki.uni.server.software.hw06.dto.request.CreateCommentRequest;
import com.harakki.uni.server.software.hw06.dto.request.UpdateCommentRequest;
import com.harakki.uni.server.software.hw06.dto.response.CommentDto;
import com.harakki.uni.server.software.hw06.service.CommentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v3")
public class CommentController {

    private final CommentService commentService;

    /**
     * GET /posts/{postId}/comments : Get all comments on the post
     *
     * @param postId Post ID (required)
     * @return List of comments received (status code 200)
     * or Internal server error (status code 500)
     */
    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<Map<String, Object>> getCommentsByPost(@PathVariable("postId") Long postId) {
        log.info("Get comments for post with id: {}", postId);
        var comments = commentService.getCommentsByPostId(postId);
        log.info("Found {} comments for post with id: {}", comments.size(), postId);
        var response = Map.of(
                "data", comments,
                "meta", Map.of(
                        "totalItems", comments.size()
                )
        );
        return ResponseEntity.ok(response);
    }

    /**
     * POST /comments : Create a new comment
     *
     * @param request (required)
     * @return Comment created (status code 201)
     * or Incorrect request data (status code 400)
     * or Internal server error (status code 500)
     */
    @PostMapping("/comments")
    public ResponseEntity<CommentDto> addComments(@Valid @RequestBody CreateCommentRequest request) {
        log.info("Create new comment from author with id: {} for post with id: {}", request.authorId(), request.postId());
        var created = commentService.createComment(request);
        log.info("Created comment with id: {}", created.id());
        var location = URI.create("/api/v3/comments/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    /**
     * GET /comments : Get list of comments
     *
     * @param page Page number (starts with 1) (optional, default to 1)
     * @param size Number of items per page (>= 1) (optional, default to 20)
     * @return List of comments received (status code 200)
     * or Internal server error (status code 500)
     */
    @GetMapping("/comments")
    public ResponseEntity<Map<String, Object>> getComments(
            @Valid @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "Page must be >= 1") Integer page,
            @Valid @RequestParam(value = "size", required = false, defaultValue = "20") @Min(value = 1, message = "Page must be >= 1") Integer size) {
        log.info("Get comment list. Page: {}, size: {}", page, size);
        var commentPage = commentService.getComments(page, size);
        log.info("Fetched {} comments", commentPage.getContent().size());
        var responseMeta = Map.of(
                "currentPage", page,
                "pageSize", size,
                "totalPages", commentPage.getTotalPages(),
                "totalItems", commentPage.getTotalElements()
        );

        var response = Map.of(
                "data", commentPage.getContent(),
                "meta", responseMeta
        );
        return ResponseEntity.ok(response);
    }

    /**
     * GET /comments/{commentId} : Get comment by ID
     *
     * @param commentId Comment ID (required)
     * @return Comment received (status code 200)
     * or Comment not found (status code 404)
     * or Internal server error (status code 500)
     */
    @GetMapping("/comments/{commentId}")
    public ResponseEntity<CommentDto> getCommentById(@PathVariable("commentId") Long commentId) {
        log.info("Get comment with id: {}", commentId);
        var comment = commentService.getCommentById(commentId);
        log.info("Found comment with id: {}", commentId);
        return ResponseEntity.ok(comment);
    }

    /**
     * PATCH /comments/{commentId} : Edit comment
     *
     * @param commentId Comment ID (required)
     * @param request   (required)
     * @return Comment updated (status code 200)
     * or Incorrect request (status code 400)
     * or Comment not found (status code 404)
     * or Internal server error (status code 500)
     */
    @PatchMapping("/comments/{commentId}")
    public ResponseEntity<CommentDto> updateComment(@PathVariable("commentId") Long commentId,
                                                    @Valid @RequestBody UpdateCommentRequest request) {
        log.info("Update comment with id: {}", commentId);
        var updated = commentService.updateComment(commentId, request);
        log.info("Updated comment with id: {}", commentId);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /comments/{commentId} : Delete comment
     *
     * @param commentId Comment ID (required)
     * @return Comment deleted (status code 204)
     * or Comment not found (status code 404)
     * or Internal server error (status code 500)
     */
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable("commentId") Long commentId) {
        log.info("Delete comment with id: {}", commentId);
        commentService.deleteComment(commentId);
        log.info("Deleted comment with id: {}", commentId);
        return ResponseEntity.noContent().build();
    }

}
