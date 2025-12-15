package com.example.resource.genericsearcher.conf;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


import com.example.resource.genericsearcher.exception.BadConfigException;
import com.example.resource.utils.ReflectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;


@Component
public class SearchClassParser {
  public List<SearchConfig> parse(Class<?> tClass) {
    return Optional.of(ReflectionUtils.getAllFields(tClass).stream().filter(field -> !field.isSynthetic())
      .filter(field -> field.isAnnotationPresent(SearchField.class)).map(field -> {
        final SearchConfig searchConfig = new SearchConfig();
        final SearchField annotation = field.getAnnotation(SearchField.class);
        searchConfig.setFieldClass(field.getType());
        searchConfig.setFieldName(field.getName());
        searchConfig
          .setEntityFieldName(StringUtils.isEmpty(annotation.fieldName()) ? field.getName() : annotation.fieldName());
        searchConfig.setAllowFilter(annotation.allowFilter());
        searchConfig.setAllowSort(annotation.allowSort());
        searchConfig.setAllowLike(annotation.allowLike());
        searchConfig.setAllowCompare(annotation.allowCompare());
        searchConfig.setParser(ReflectionUtils.instance(annotation.parser()));
        searchConfig.setValidator(ReflectionUtils.instance(annotation.validator()));
        searchConfig.setJoinField(StringUtils.isNotEmpty(annotation.joinField()) ? annotation.joinField() : null);
        return searchConfig;
      }).collect(Collectors.toList())).filter(list -> !list.isEmpty())
      .orElseThrow(() -> new BadConfigException(
        "%s does not have any field annotated with %s, please add that annotation for the fields you want to use as search criteria",
        tClass.getSimpleName(), SearchField.class.getSimpleName()));
  }

}
