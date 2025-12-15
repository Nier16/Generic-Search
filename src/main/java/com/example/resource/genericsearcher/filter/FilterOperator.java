package com.example.resource.genericsearcher.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Getter
public enum FilterOperator {
    GT(">"), LT("<"), EGT(">:"), ELT("<:"), LIKE("::"), EQ(":"), IN(":>", new SearchValueSeparatorSplitter("\\|"), true),
    NOT_IN(":<"), IS_NULL(":::");

    public static final List<FilterOperator> COMPARE_OPERATORS = List.of(GT, LT, EGT, ELT);

    public static final List<String> OPERATORS_EXPRESSIONS = Arrays.stream(values()).map(FilterOperator::getExpression)
            .collect(Collectors.toList());

    private final String expression;

    private final SearchValueSplitter splitter;

    private final boolean allowMultipleValues;

    FilterOperator(String expression) {
        this.expression = expression;
        this.splitter = new DefaultSearchValueSplitter();
        this.allowMultipleValues = false;
    }
}
