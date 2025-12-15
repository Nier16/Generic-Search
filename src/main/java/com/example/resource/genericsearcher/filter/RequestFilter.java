package com.example.resource.genericsearcher.filter;

import com.example.resource.genericsearcher.conf.JoinOperation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class RequestFilter implements JoinOperation, RequestFilterBase {
    private String field;

    private FilterOperator operator;

    private Object value;

    private String joinField;

    public RequestFilter(String field, FilterOperator operator, Object value) {
        this.field = field;
        this.operator = operator;
        this.value = value;
    }
}
