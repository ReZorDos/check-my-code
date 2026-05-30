package com.technokratos.agona.mapper;

import com.technokratos.agona.api.dto.ReviewResponseDto;
import com.technokratos.agona.model.ReviewComment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ReviewMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "reviewAssignment.id", target = "assignmentId")
    @Mapping(target = "replies", ignore = true)
    ReviewResponseDto toDto(ReviewComment reviewComment);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "reviewAssignment.id", target = "assignmentId")
    @Mapping(target = "replies", ignore = true)
    ReviewResponseDto toDtoFlat(ReviewComment reviewComment);
}
