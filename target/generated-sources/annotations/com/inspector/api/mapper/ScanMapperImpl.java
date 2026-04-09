package com.inspector.api.mapper;

import com.inspector.api.dto.response.ScanResponse;
import com.inspector.domain.model.Scan;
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
public class ScanMapperImpl implements ScanMapper {

    @Override
    public ScanResponse toDto(Scan scan) {
        if ( scan == null ) {
            return null;
        }

        ScanResponse.ScanResponseBuilder scanResponse = ScanResponse.builder();

        scanResponse.processedFiles( scan.getTotalFilesAnalyzed() );
        scanResponse.id( scan.getId() );
        scanResponse.errorMessage( scan.getErrorMessage() );
        scanResponse.overallScore( scan.getOverallScore() );
        scanResponse.startedAt( scan.getStartedAt() );
        scanResponse.completedAt( scan.getCompletedAt() );
        scanResponse.totalIssues( scan.getTotalIssues() );
        scanResponse.criticalIssues( scan.getCriticalIssues() );
        scanResponse.highIssues( scan.getHighIssues() );
        scanResponse.mediumIssues( scan.getMediumIssues() );
        scanResponse.lowIssues( scan.getLowIssues() );

        scanResponse.status( scan.getStatus().name() );

        return scanResponse.build();
    }

    @Override
    public List<ScanResponse> toDtoList(List<Scan> scans) {
        if ( scans == null ) {
            return null;
        }

        List<ScanResponse> list = new ArrayList<ScanResponse>( scans.size() );
        for ( Scan scan : scans ) {
            list.add( toDto( scan ) );
        }

        return list;
    }
}
