package com.example.resource.genericsearcher.conf.fieldvalueparser;

public class DefaultFieldValueValidator implements FieldValueValidator {
  @Override
  public boolean validate(Object value) {
    return true;
  }
}
