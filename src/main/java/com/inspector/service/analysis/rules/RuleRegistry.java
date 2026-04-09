package com.inspector.service.analysis.rules;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleRegistry {

    private final List<Rule> rules;

    public List<Rule> getAllRules() {
        return rules;
    }

    public List<Rule> getRulesByCategory(com.inspector.domain.enums.IssueCategory category) {
        return rules.stream()
                .filter(r -> r.getCategory() == category)
                .toList();
    }
}
