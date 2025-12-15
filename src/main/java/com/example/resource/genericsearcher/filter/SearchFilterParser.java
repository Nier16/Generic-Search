package com.example.resource.genericsearcher.filter;


import com.example.resource.genericsearcher.conf.SearchConfig;
import com.example.resource.genericsearcher.exception.GenericSearchException;
import com.example.resource.genericsearcher.utils.SearchConstants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SearchFilterParser {
  public List<RequestFilterBase> parse(String filterRequest, List<SearchConfig> config) throws GenericSearchException {
    if (StringUtils.isBlank(filterRequest)) {
      return new ArrayList<>();
    }
    if (config.isEmpty()) {
      throw new GenericSearchException("Filtering is not allowed for this resource");
    }
    final String filterRequestDecoded = URLDecoder.decode(filterRequest, StandardCharsets.UTF_8);
    final List<RequestFilterBase> filters = new ArrayList<>();
    final List<String> split = Arrays.stream(filterRequestDecoded.split(SearchConstants.SEPARATOR))
      .collect(Collectors.toList());
    for (String filter : split) {
      final FilterOperator operator = this.getFilterOperator(filter);
      if (operator == null) {
        throw new GenericSearchException(
          "The search part '%s' is poorly formatted, no operator found, allowed operators are %s", split,
          FilterOperator.OPERATORS_EXPRESSIONS);
      }
      final String name = filter.split(operator.getExpression())[0];
      final String value = filter.split(operator.getExpression())[1];
      final SearchConfig conf = config.stream().filter(c -> name.equalsIgnoreCase(c.getFieldName())).findFirst()
        .orElseThrow(() -> new GenericSearchException("Criteria '%s' is not a valid search field", name));
      if (!conf.isAllowFilter()) {
        throw new GenericSearchException("Criteria '%s' is not allowed for filtering", conf.getFieldName());
      }
      final List<String> values = operator.getSplitter().split(value);
      final List<Object> parsedValues = new ArrayList<>();
      for (String v : values) {
        parsedValues.add(conf.getParser().parse(v, conf.getFieldClass()));
      }
      this.operatorAllowed(operator, conf);
      if (conf.getValidator() != null
        && parsedValues.stream().anyMatch(parsedValue -> !conf.getValidator().validate(parsedValue))) {
        throw new GenericSearchException("Bad Conf");
      }
      filters.add(new RequestFilter(conf.getEntityFieldName(), operator,
        operator.isAllowMultipleValues() ? parsedValues : parsedValues.get(0), conf.getJoinField()));
    }
    return filters;
  }

  private FilterOperator getFilterOperator(String filter) throws GenericSearchException {
    for (FilterOperator operator : Arrays.stream(FilterOperator.values())
      .sorted(((o1, o2) -> Integer.compare(o1.getExpression().length(), o2.getExpression().length()) * -1))
      .collect(Collectors.toList())) {
      if (!filter.contains(operator.getExpression())) {
        continue;
      }
      if (this.getFilterOperator(filter.replace(operator.getExpression(), "")) != null) {
        throw new GenericSearchException(
          "The search part '%s' is poorly formatted, multiple operator found, keep in mind that expressions %s are reserved for operators only",
          filter, FilterOperator.OPERATORS_EXPRESSIONS);
      }
      return operator;
    }
    return null;
  }

  private void operatorAllowed(FilterOperator operator, SearchConfig searchConfig) throws GenericSearchException {
    if (!searchConfig.isAllowLike() && FilterOperator.LIKE.equals(operator)) {
      throw new GenericSearchException("Like not allowed for field %s", searchConfig.getFieldName());
    }

    if (!searchConfig.isAllowCompare() && FilterOperator.COMPARE_OPERATORS.contains(operator)) {
      throw new GenericSearchException("Compare not allowed for field %s", searchConfig.getFieldName());
    }
  }
}
