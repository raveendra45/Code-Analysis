package com.inspector.api.mapper;

import com.inspector.api.dto.response.ProjectResponse;
import com.inspector.domain.model.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectMapper {
    @Mapping(target = "sourceType", expression = "java(project.getSourceType().name())")
    ProjectResponse toDto(Project project);

    List<ProjectResponse> toDtoList(List<Project> projects);
}
