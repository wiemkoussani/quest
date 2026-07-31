package com.africinvest.erp.dto.commons;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResultListWrapper<T> {

  private Long count;

  private Collection<T> results;

  private Map<String, Object> totals;

  public ResultListWrapper(Long count, Collection<T> results) {
    super();
    this.count = count;
    this.results = results;
    this.totals = new HashMap<String, Object>();
  }

  public List<T> getList() {
    return (List<T>) results;
  }
}
