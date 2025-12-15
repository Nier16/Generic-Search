package com.example.resource.genericsearcher.sort;

import com.example.resource.genericsearcher.conf.SearchConfig;
import com.example.resource.genericsearcher.exception.GenericSearchException;
import com.example.resource.genericsearcher.utils.SearchConstants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SearchSortParser {
    public List<RequestOrder> parse(String sortRequest, List<SearchConfig> config) throws GenericSearchException {
        if (StringUtils.isBlank(sortRequest)) {
            return Collections.emptyList();
        }
        if (config.isEmpty()) {
            throw new GenericSearchException("Sorting is not allowed for this resource");
        }
        final String filterRequestDecoded = URLDecoder.decode(sortRequest, StandardCharsets.UTF_8);
        final List<RequestOrder> orders = new ArrayList<>();
        final List<String> split = Arrays.stream(filterRequestDecoded.split(SearchConstants.SEPARATOR))
                .collect(Collectors.toList());
        for (String order : split) {
            final OrderDirection orderDirection = this.getSortOrder(order);
            final String name = order.replace(orderDirection.getExpression(), "");
            final SearchConfig conf = config.stream().filter(c -> name.equalsIgnoreCase(c.getFieldName())).findFirst()
                    .orElseThrow(() -> new GenericSearchException("Sort '%s' is not a valid sort criteria", name));
            if (!conf.isAllowSort()) {
                throw new GenericSearchException("Criteria '%s' is not allowed for sorting", conf.getFieldName());
            }
            orders.add(new RequestOrder(conf.getEntityFieldName(), orderDirection, conf.getJoinField()));
        }
        return orders;
    }

    private OrderDirection getSortOrder(String filter) {
        if (filter.startsWith(OrderDirection.DESC.getExpression())) {
            return OrderDirection.DESC;
        }
        return OrderDirection.ASC;
    }
}
