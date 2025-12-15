package com.example.resource.genericsearcher.conf.fieldvalueparser;

import java.lang.reflect.Type;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;

@NoArgsConstructor
public class DefaultParser implements FieldValueParser {
  private static final ObjectMapper objectMapper = new ObjectMapper();

  @SneakyThrows
  @Override
  public Object parse(String input, Class<?> tClass) throws RuntimeException {
    if (input == null) {
      return null;
    }
    final TypeReference<ObjectWrapper<?>> typeRef = new TypeReference<>() {
      @Override
      public Type getType() {
        return objectMapper.getTypeFactory().constructParametricType(ObjectWrapper.class, tClass);
      }
    };
    try {
      return objectMapper.readValue(this.wrap(input), typeRef).getValue();
    } catch (Exception e) {
      return objectMapper.readValue(this.wrap(String.format("\"%s\"", input)), typeRef).getValue();
    }

  }

  private String wrap(String input) {
    return String.format("{ \"%s\" : %s }", "value", input);
  }

  @Getter
  @Setter
  @NoArgsConstructor
  private static class ObjectWrapper<T> {
    private T value;
  }
}
