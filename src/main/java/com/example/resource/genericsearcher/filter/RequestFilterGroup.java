package com.example.resource.genericsearcher.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestFilterGroup implements RequestFilterBase {
  private FilterGroupOperator operator;

  private List<? extends RequestFilterBase> filters;

  public static RequestFilterGroup and(final List<? extends RequestFilterBase> filters) {
    return new RequestFilterGroup(FilterGroupOperator.AND, filters);
  }

  public static RequestFilterGroup or(final List<? extends RequestFilterBase> filters) {
    return new RequestFilterGroup(FilterGroupOperator.OR, filters);
  }
}
