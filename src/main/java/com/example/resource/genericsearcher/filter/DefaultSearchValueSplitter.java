package com.example.resource.genericsearcher.filter;

import java.util.Collections;
import java.util.List;

public class DefaultSearchValueSplitter implements SearchValueSplitter {
  @Override
  public List<String> split(String value) {
    return Collections.singletonList(value);
  }
}
