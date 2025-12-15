package com.example.resource.genericsearcher.conf;

import com.example.resource.genericsearcher.conf.fieldvalueparser.FieldValueParser;
import com.example.resource.genericsearcher.conf.fieldvalueparser.FieldValueValidator;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
public class SearchConfig {
    private String fieldName;

    private String entityFieldName;

    private Class<?> fieldClass;

    private FieldValueParser parser;

    private String joinField;

    private boolean allowFilter;

    private boolean allowLike;

    private boolean allowCompare;

    private boolean allowSort;

    private FieldValueValidator validator;
}
