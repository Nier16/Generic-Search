package com.example.resource.genericsearcher.conf;

import java.lang.reflect.Field;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Component
public class DescriptionGenerator {
    private static final String GENERIC_SEARCH_DESCRIPTION =
            "*This endpoint implement the generic search* \n\n" +
            "Filters : \n\n" +
            "\t- use query param search\n\n" +
            "\t- example : search={FIELD}{OPERATOR}{DATA},{FIELD2}{OPERATOR2}{DATA2}\n\n" +
            "\t- one field can be used many times\n\n" +
            "\t- the list of fields and there accepted operators are described just after.\n\n" +
            "Sort : \n\n" +
            "\t- use query param sort\n\n" +
            "\t- example : sort={FIELD},-{FIELD2}\n\n" +
            "\t- you can use multiple fields sort, so if the first field value is same for 2 results, the second field value is used to sort theme\n\n" +
            "\t- by default the sort is asc, add '-' before the field name to revert the sort based on that field\n\n" +
            "\t- Fields that accept sort are listed in 'fields' section\n\n" +
            "Paging : \n\n" +
            "\t- use params page and perPage\n\n" +
            "Filters Operators : \n\n" +
            "\t- Equals : ':' (FIELD:VALUE)\n\n" +
            "\t- Like : '::' (FIELD::VALUE)\n\n" +
            "\t- Greater than : '>' (FIELD>VALUE)\n\n" +
            "\t- Lower than : '<' (FIELD<VALUE)\n\n" +
            "\t- Equals or Greater than : '>:' (FIELD>:VALUE)\n\n" +
            "\t- Equals or Lower than : '<:' (FIELD<:VALUE)\n\n" +
            "Allowed fields : ";

    public String generate(List<Field> fields) {
      final StringJoiner joiner = new StringJoiner("\n\n");
      joiner.add(GENERIC_SEARCH_DESCRIPTION);
      fields.stream().filter(f -> f.isAnnotationPresent(SearchField.class)).collect(Collectors.toList())
        .forEach(field -> {
          final SearchField searchField = field.getAnnotation(SearchField.class);
          final StringJoiner operations = new StringJoiner(", ");
          Stream
            .of(new OperationEntry("Sort", searchField.allowSort()),
              new OperationEntry("Filter", searchField.allowFilter()),
              new OperationEntry("Compare", searchField.allowCompare()),
              new OperationEntry("Like", searchField.allowLike()))
            .filter(OperationEntry::isAllowed).map(OperationEntry::getOperation).forEach(operations::add);
          joiner.add("\t" + field.getName() + " : " + operations);
        });
      return joiner.toString();
    }

    @Getter
    @AllArgsConstructor
    private static class OperationEntry {
      private String operation;

      private boolean allowed;
    }
}
