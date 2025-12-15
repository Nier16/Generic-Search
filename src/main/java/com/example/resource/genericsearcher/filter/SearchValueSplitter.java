package com.example.resource.genericsearcher.filter;

import java.util.List;

public interface SearchValueSplitter {
  List<String> split(String value);
}
