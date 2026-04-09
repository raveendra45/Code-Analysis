package com.inspector.api.mapper;

import com.inspector.api.dto.response.IssueResponse;
import com.inspector.domain.model.Issue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IssueMapper {
    @Mapping(target = "category", expression = "java(issue.getCategory().name())")
    @Mapping(target = "severity", expression = "java(issue.getSeverity().name())")
    IssueResponse toDto(Issue issue);

    List<IssueResponse> toDtoList(List<Issue> issues);
}
