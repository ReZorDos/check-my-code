package com.technokratos.agona.mapper;

import com.technokratos.agona.api.dto.ReviewAssignmentDto;
import com.technokratos.agona.model.ReviewAssignment;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ReviewAssignmentMapper {

    List<ReviewAssignmentDto> toDto(List<ReviewAssignment> reviewAssignment);

}
