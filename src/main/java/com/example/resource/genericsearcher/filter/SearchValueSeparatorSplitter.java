package com.example.resource.genericsearcher.filter;

import java.util.Arrays;
import java.util.List;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class SearchValueSeparatorSplitter implements SearchValueSplitter {
  private final String separator;

  @Override
  public List<String> split(String value) {
    return Arrays.asList(value.split(separator));
  }

}
