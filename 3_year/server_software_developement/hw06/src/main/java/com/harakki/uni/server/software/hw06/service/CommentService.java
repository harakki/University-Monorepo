package com.harakki.uni.server.software.hw06.service;

import com.harakki.uni.server.software.hw06.dto.mapper.CommentMapper;
import com.harakki.uni.server.software.hw06.dto.request.CreateCommentRequest;
import com.harakki.uni.server.software.hw06.dto.request.UpdateCommentRequest;
import com.harakki.uni.server.software.hw06.dto.response.CommentDto;
import com.harakki.uni.server.software.hw06.exception.ResourceNotFoundException;
import com.harakki.uni.server.software.hw06.repository.CommentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;

    public List<CommentDto> getCommentsByPostId(Long postId) {
        log.debug("Call getCommentsByPostId with postId: {}", postId);
        var comments = commentRepository.findByPostId(postId);
        return comments.stream().map(commentMapper::toCommentDto).toList();
    }

    public Page<CommentDto> getComments(int page, int size) {
        log.debug("Call getComments with page: {}, size: {}", page, size);
        var pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        var pageResult = commentRepository.findAll(pageable);
        return pageResult.map(commentMapper::toCommentDto);
    }

    public CommentDto getCommentById(Long commentId) {
        log.debug("Call getCommentById with commentId: {}", commentId);
        return commentRepository.findById(commentId).map(commentMapper::toCommentDto)
                .orElseThrow(() -> {
                    log.error("Comment with id {} not found", commentId);
                    return new ResourceNotFoundException("Comment " + commentId + " not found.");
                });
    }

    @Transactional
    public CommentDto createComment(CreateCommentRequest request) {
        log.debug("Call createComment with data: {}", request);
        var comment = commentMapper.toEntity(request);
        var savedComment = commentRepository.save(comment);
        log.info("Created comment with id: {}", savedComment.getId());
        return commentMapper.toCommentDto(savedComment);
    }

    @Transactional
    public CommentDto updateComment(Long commentId, UpdateCommentRequest request) {
        log.debug("Call updateComment with commentId: {} data: {}", commentId, request);
        var comment = commentRepository.findById(commentId)
                .orElseThrow(() -> {
                    log.error("Comment with id {} not found for update", commentId);
                    return new ResourceNotFoundException("Comment " + commentId + " not found.");
                });

        commentMapper.partialUpdate(request, comment);
        var updatedComment = commentRepository.save(comment);
        log.info("Updated comment with id: {}", commentId);
        return commentMapper.toCommentDto(updatedComment);
    }

    @Transactional
    public void deleteComment(Long commentId) {
        log.debug("Call deleteComment with commentId: {}", commentId);
        var comment = commentRepository.findById(commentId)
                .orElseThrow(() -> {
                    log.error("Comment with id {} not found for deletion", commentId);
                    return new ResourceNotFoundException("Comment " + commentId + " not found.");
                });
        commentRepository.delete(comment);
        log.info("Deleted comment with id: {}", commentId);
    }

}
