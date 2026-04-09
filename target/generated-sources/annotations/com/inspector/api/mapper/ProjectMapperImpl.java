package com.inspector.api.mapper;

import com.inspector.api.dto.response.ProjectResponse;
import com.inspector.domain.model.Project;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-06T16:49:38+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.6 (Oracle Corporation)"
)
@Component
public class ProjectMapperImpl implements ProjectMapper {

    @Override
    public ProjectResponse toDto(Project project) {
        if ( project == null ) {
            return null;
        }

        ProjectResponse.ProjectResponseBuilder projectResponse = ProjectResponse.builder();

        projectResponse.id( project.getId() );
        projectResponse.name( project.getName() );
        projectResponse.sourceUrl( project.getSourceUrl() );
        projectResponse.springBootVersion( project.getSpringBootVersion() );
        projectResponse.javaVersion( project.getJavaVersion() );
        projectResponse.createdAt( project.getCreatedAt() );

        projectResponse.sourceType( project.getSourceType().name() );

        return projectResponse.build();
    }

    @Override
    public List<ProjectResponse> toDtoList(List<Project> projects) {
        if ( projects == null ) {
            return null;
        }

        List<ProjectResponse> list = new ArrayList<ProjectResponse>( projects.size() );
        for ( Project project : projects ) {
            list.add( toDto( project ) );
        }

        return list;
    }
}
