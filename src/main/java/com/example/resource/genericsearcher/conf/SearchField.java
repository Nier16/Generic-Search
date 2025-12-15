package com.example.resource.genericsearcher.conf;

import com.example.resource.genericsearcher.conf.fieldvalueparser.DefaultFieldValueValidator;
import com.example.resource.genericsearcher.conf.fieldvalueparser.DefaultParser;
import com.example.resource.genericsearcher.conf.fieldvalueparser.FieldValueParser;
import com.example.resource.genericsearcher.conf.fieldvalueparser.FieldValueValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface SearchField {
    Class<? extends FieldValueParser> parser() default DefaultParser.class;

    Class<? extends FieldValueValidator> validator() default DefaultFieldValueValidator.class;

    String joinField() default "";

    String fieldName() default "";

    boolean allowSort() default true;

    boolean allowFilter() default true;

    boolean allowLike() default true;

    boolean allowCompare() default false;
}
