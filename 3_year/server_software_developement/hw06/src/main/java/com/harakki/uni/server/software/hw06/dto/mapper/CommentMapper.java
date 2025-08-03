package com.harakki.uni.server.software.hw06.dto.mapper;

import com.harakki.uni.server.software.hw06.dto.request.CreateCommentRequest;
import com.harakki.uni.server.software.hw06.dto.request.UpdateCommentRequest;
import com.harakki.uni.server.software.hw06.dto.response.CommentDto;
import com.harakki.uni.server.software.hw06.model.Comment;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CommentMapper {

    /**
     * Convert comment entity to DTO
     *
     * @param comment comment entity (should <b>not</b> be null)
     * @return Comment DTO with filled-in fields:
     * <ul>
     * <li>id</li>
     * <li>text</li>
     * <li>authorId</li>
     * <li>postId</li>
     * <li>createdAt</li>
     * <li>updatedAt</li>
     * </ul>
     */
    CommentDto toCommentDto(Comment comment);

    /**
     * Convert comment creation request to comment entity
     *
     * @param createCommentRequest comment creation request with filled-in fields:
     *                             <ul>
     *                             <li>text (should <b>not</b> be empty)</li>
     *                             <li>authorId</li>
     *                             <li>postId</li>
     *                             </ul>
     * @return New comment entity without ID and timestamps
     */
    Comment toEntity(CreateCommentRequest createCommentRequest);

    /**
     * Updates non-null comment entity "text" field from the comment update request
     *
     * @param updateCommentRequest update comment request with updated "text" field
     * @param comment              target comment entity for update (should <b>not</b> be null)
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(UpdateCommentRequest updateCommentRequest, @MappingTarget Comment comment);

}
