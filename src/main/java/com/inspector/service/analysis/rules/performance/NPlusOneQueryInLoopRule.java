package com.inspector.service.analysis.rules.performance;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.WhileStmt;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class NPlusOneQueryInLoopRule implements Rule {

    @Override
    public String getId() { return "SB-PER-002"; }

    @Override
    public String getName() { return "Repository Call Inside Loop (N+1 Risk)"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.PERFORMANCE; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.CRITICAL; }

    @Override
    public String getRecommendation() {
        return "Refactor the repository call to fetch all required data in a single batch (e.g. findByIdIn) outside the loop.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        // Find loops: for, foreach, while
        List<ForStmt> forLoops = cu.findAll(ForStmt.class);
        List<ForEachStmt> foreachLoops = cu.findAll(ForEachStmt.class);
        List<WhileStmt> whileLoops = cu.findAll(WhileStmt.class);

        analyzeLoops(forLoops, issues, filePath, scan);
        analyzeLoops(foreachLoops, issues, filePath, scan);
        analyzeLoops(whileLoops, issues, filePath, scan);

        return issues;
    }

    private void analyzeLoops(List<?> loops, List<Issue> issues, String filePath, Scan scan) {
        for (Object loop : loops) {
            com.github.javaparser.ast.Node node = (com.github.javaparser.ast.Node) loop;
            List<MethodCallExpr> calls = node.findAll(MethodCallExpr.class);
            
            for (MethodCallExpr call : calls) {
                String scope = call.getScope().map(Object::toString).orElse("").toLowerCase();
                String methodName = call.getNameAsString().toLowerCase();
                
                // Heuristic: calls on objects named...repository, ...repo, or common DB methods
                if (scope.contains("repo") || scope.contains("repository") || 
                    methodName.startsWith("find") || methodName.startsWith("get")) {
                    
                    issues.add(buildIssue(
                            scan, 
                            filePath, 
                            call.getBegin().isPresent() ? call.getBegin().get().line : 0, 
                            call.getBegin().isPresent() ? call.getBegin().get().column : 0, 
                            call.toString(), 
                            "Detected database/repository call inside a loop. This is a classic N+1 performance bottleneck."
                    ));
                }
            }
        }
    }
}
