package com.inspector.api.mapper;

import com.inspector.api.dto.response.IssueResponse;
import com.inspector.domain.model.Issue;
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
public class IssueMapperImpl implements IssueMapper {

    @Override
    public IssueResponse toDto(Issue issue) {
        if ( issue == null ) {
            return null;
        }

        IssueResponse.IssueResponseBuilder issueResponse = IssueResponse.builder();

        issueResponse.id( issue.getId() );
        issueResponse.ruleId( issue.getRuleId() );
        issueResponse.ruleName( issue.getRuleName() );
        issueResponse.filePath( issue.getFilePath() );
        if ( issue.getLineNumber() != null ) {
            issueResponse.lineNumber( issue.getLineNumber() );
        }
        if ( issue.getColumnNumber() != null ) {
            issueResponse.columnNumber( issue.getColumnNumber() );
        }
        issueResponse.description( issue.getDescription() );
        issueResponse.recommendation( issue.getRecommendation() );
        issueResponse.codeSnippet( issue.getCodeSnippet() );

        issueResponse.category( issue.getCategory().name() );
        issueResponse.severity( issue.getSeverity().name() );

        return issueResponse.build();
    }

    @Override
    public List<IssueResponse> toDtoList(List<Issue> issues) {
        if ( issues == null ) {
            return null;
        }

        List<IssueResponse> list = new ArrayList<IssueResponse>( issues.size() );
        for ( Issue issue : issues ) {
            list.add( toDto( issue ) );
        }

        return list;
    }
}
