package com.example.resource.genericsearcher.sort;

import com.example.resource.genericsearcher.conf.JoinOperation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Setter
public class RequestOrder implements JoinOperation {
  private String field;

  private OrderDirection direction;

  private String joinField;

  public RequestOrder(String field, OrderDirection direction) {
    this.field = field;
    this.direction = direction;
  }
}
