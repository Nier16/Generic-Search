package com.example.resource.genericsearcher;

import com.example.resource.genericsearcher.conf.JoinOperation;
import com.example.resource.genericsearcher.conf.SearchClassParser;
import com.example.resource.genericsearcher.conf.SearchConfig;
import com.example.resource.genericsearcher.exception.BadConfigException;
import com.example.resource.genericsearcher.exception.GenericSearchException;
import com.example.resource.genericsearcher.filter.*;
import com.example.resource.genericsearcher.paging.SearchPaging;
import com.example.resource.genericsearcher.sort.OrderDirection;
import com.example.resource.genericsearcher.sort.RequestOrder;
import com.example.resource.genericsearcher.sort.SearchSortParser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
@AllArgsConstructor
public class SearchExecutor {

  private final EntityManager em;

  private final SearchClassParser searchClassParser;

  private final SearchFilterParser searchFilterParser;

  private final SearchSortParser searchSortParser;

  public <T> SearchResult<T> filter(Class<T> entityClass, String filter, String sort) throws GenericSearchException {
    return this.filter(entityClass, entityClass, filter, sort, null);
  }

  public <T> SearchResult<T> filter(Class<T> entityClass, String filter, String sort, SearchPaging searchPaging)
    throws GenericSearchException {
    return this.filter(entityClass, entityClass, filter, sort, searchPaging);
  }

  public <T> SearchResult<T> filter(Class<T> entityClass, Class<?> searchClass, String filter, String sort,
    SearchPaging searchPaging) throws GenericSearchException {
    final List<SearchConfig> configs = this.searchClassParser.parse(searchClass);
    return this.filter(entityClass, this.searchFilterParser.parse(filter, configs),
      this.searchSortParser.parse(sort, configs), searchPaging);
  }

  public <T> SearchResult<T> filter(Class<T> entityClass, Class<?> searchClass, String filter,
                                    List<RequestFilterBase> additionalFilters, String sort, SearchPaging searchPaging) throws GenericSearchException {
    final List<SearchConfig> configs = this.searchClassParser.parse(searchClass);
    final List<RequestFilterBase> filters = this.searchFilterParser.parse(filter, configs);
    filters.addAll(additionalFilters);
    return this.filter(entityClass, filters, this.searchSortParser.parse(sort, configs), searchPaging);
  }

  public <T> SearchResult<T> filter(Class<T> entityClass, List<RequestFilterBase> filters) {
    return this.filter(entityClass, filters, Collections.emptyList(), null);
  }

  public <T> SearchResult<T> filter(Class<T> tClass, List<RequestFilterBase> filters, List<RequestOrder> requestOrders,
    SearchPaging searchPaging) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<T> cq = cb.createQuery(tClass);
    final Root<T> root = cq.from(tClass);
    cq.where(cb.and(this.buildPredicates(root, cb, filters)));
    cq.orderBy(this.buildSorts(root, cb, requestOrders));
    final TypedQuery<T> query = em.createQuery(cq);
    if (searchPaging != null && searchPaging.isUsable()) {
      // RESULT WITH PAGING
      query.setFirstResult(searchPaging.getStart());
      query.setMaxResults(searchPaging.getPerPage());
      final var dataSet = query.getResultList();

      // COUNT TOTAL RESULTS
      final var cqCount = cb.createQuery(Long.class);
      final var rootCount = cqCount.from(tClass);
      cqCount.select(cb.count(rootCount)).where(cb.and(this.buildPredicates(rootCount, cb, filters)));
      final Long count = em.createQuery(cqCount).getSingleResult();

      return new SearchResult<>(dataSet, count);
    }

    // NO NEED TO EXEC COUNT RESULT QUERY AS THE RESULT OF SEARCH CONTAIN ALL RESULTS
    final var dataSet = query.getResultList();
    return new SearchResult<>(dataSet, (long) dataSet.size());
  }

  private <T> Predicate[] buildPredicates(Root<T> root, CriteriaBuilder cb, List<RequestFilterBase> filters) {
    final Map<String, Join<T, ?>> joinMap = new HashMap<>();
    return this.toArray(filters.stream().map(f -> this.manageFilter(root, joinMap, cb, f)).filter(Objects::nonNull)
      .collect(Collectors.toList()));
  }

  private <T> List<Order> buildSorts(Root<T> root, CriteriaBuilder cb, List<RequestOrder> requestOrders) {
    final Map<String, Join<T, ?>> joinMap = new HashMap<>();
    return requestOrders.stream().map(o -> this.applyOrder(this.getFrom(root, o, joinMap), cb, o))
      .collect(Collectors.toList());
  }

  private <T> Predicate manageFilter(Root<T> root, Map<String, Join<T, ?>> joinMap, CriteriaBuilder cb,
    RequestFilterBase filter) {
    if (RequestFilter.class.isAssignableFrom(filter.getClass())) {
      final RequestFilter requestFilter = (RequestFilter) filter;
      return this.applyFilter(this.getFrom(root, requestFilter, joinMap), cb, requestFilter);
    }
    if (RequestFilterGroup.class.isAssignableFrom(filter.getClass())) {
      final RequestFilterGroup group = (RequestFilterGroup) filter;
      Predicate[] predicates = this.toArray(
        group.getFilters().stream().map(f -> this.manageFilter(root, joinMap, cb, f)).collect(Collectors.toList()));
      return FilterGroupOperator.OR.equals(group.getOperator()) ? cb.or(predicates) : cb.and(predicates);
    }
    throw new BadConfigException("%s is not configured to be used as filter class", filter.getClass().getSimpleName());
  }

  private <T> Order applyOrder(From<T, ?> from, CriteriaBuilder cb, RequestOrder order) {
    final var path = from.get(order.getField());
    return OrderDirection.DESC.equals(order.getDirection()) ? cb.desc(path) : cb.asc(path);
  }

  private <T, K extends Comparable<K>> Predicate applyFilter(From<T, ?> from, CriteriaBuilder cb,
    RequestFilter filter) {

    switch (filter.getOperator()) {
    case EQ:
      return cb.equal(from.get(filter.getField()), filter.getValue());
    case GT:
      return cb.greaterThan(from.get(filter.getField()), (K) this.applyCompare(filter));
    case LT:
      return cb.lessThan(from.get(filter.getField()), (K) this.applyCompare(filter));
    case EGT:
      return cb.greaterThanOrEqualTo(from.get(filter.getField()), (K) this.applyCompare(filter));
    case ELT:
      return cb.lessThanOrEqualTo(from.get(filter.getField()), (K) this.applyCompare(filter));
    case LIKE:
      return cb.like(from.get(filter.getField()), "%" + filter.getValue() + "%");
    case IN:
      return from.get(filter.getField()).in(filter.getValue());
    case NOT_IN:
      return cb.not(from.get(filter.getField()).in(filter.getValue()));
    case IS_NULL:
      return cb.isNull(from.get(filter.getField()));
    default:
      return null;
    }
  }

  private Predicate[] toArray(List<Predicate> predicates) {
    final var predicatesArray = new Predicate[predicates.size()];
    for (var i = 0; i < predicates.size(); i++) {
      predicatesArray[i] = predicates.get(i);
    }
    return predicatesArray;
  }

  private <K extends Comparable<K>> K applyCompare(RequestFilter requestFilter) {
    if (Comparable.class.isAssignableFrom(requestFilter.getValue().getClass())) {
      return (K) requestFilter.getValue();
    }
    throw new BadConfigException(
      "The value %s of field %s that have class %s does not implement %s, so it can't be used with operator %s",
      requestFilter.getValue(), requestFilter.getField(), requestFilter.getValue().getClass().getSimpleName(),
      Comparable.class.getSimpleName(), requestFilter.getOperator().getExpression());
  }

  private <T> From<T, ?> getFrom(Root<T> root, JoinOperation joinOperation, Map<String, Join<T, ?>> storedJoins) {
    if (joinOperation.getJoinField() == null) {
      return root;
    }
    if (!storedJoins.containsKey(joinOperation.getJoinField())) {
      storedJoins.put(joinOperation.getJoinField(), root.join(joinOperation.getJoinField()));
    }
    return storedJoins.get(joinOperation.getJoinField());
  }

}
