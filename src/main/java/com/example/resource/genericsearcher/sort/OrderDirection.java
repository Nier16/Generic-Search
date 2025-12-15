package com.example.resource.genericsearcher.sort;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum OrderDirection {
  DESC("-"), ASC("+");

  private final String expression;
}
