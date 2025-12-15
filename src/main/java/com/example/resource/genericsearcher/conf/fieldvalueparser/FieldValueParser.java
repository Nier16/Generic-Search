package com.example.resource.genericsearcher.conf.fieldvalueparser;

import com.example.resource.genericsearcher.exception.GenericSearchException;

public interface FieldValueParser {
  Object parse(String input, Class<?> type) throws GenericSearchException;
}
