package com.example.resource.genericsearcher.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FilterGroupOperator {
  AND("&&"), OR("||");

  private final String expression;
}
