package com.inspector.api.mapper;

import com.inspector.api.dto.response.ScanResponse;
import com.inspector.domain.model.Scan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ScanMapper {
    @Mapping(target = "status", expression = "java(scan.getStatus().name())")
    @Mapping(target = "processedFiles", source = "totalFilesAnalyzed")
    ScanResponse toDto(Scan scan);

    List<ScanResponse> toDtoList(List<Scan> scans);
}
