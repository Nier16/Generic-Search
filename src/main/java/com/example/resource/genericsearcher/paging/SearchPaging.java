package com.example.resource.genericsearcher.paging;

import com.example.resource.genericsearcher.exception.GenericSearchException;
import com.example.resource.genericsearcher.utils.SearchConstants;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SearchPaging {
  public static final Integer UNLIMITED = -1;

  private Integer page;

  private Integer perPage;

  public SearchPaging(Integer page, Integer perPage) throws GenericSearchException {
    this.page = page;
    this.perPage = UNLIMITED.equals(perPage) ? Integer.MAX_VALUE : perPage;
    this.validate();
  }

  public SearchPaging(Integer page, Integer perPage, Integer maxPerPage) throws GenericSearchException {
    this(page, perPage);
    if (perPage > maxPerPage) {
      this.perPage = maxPerPage;
    }
  }

  public boolean isUsable() {
    return this.perPage != null && this.page != null;
  }

  public Integer getStart() {
    return this.perPage * (this.page - 1);
  }

  private void validate() throws GenericSearchException {
    if (page != null && page <= 0) {
      throw new GenericSearchException("The page should be > 0");
    }
    if (page == null && perPage != null) {
      throw new GenericSearchException("PerPage should be used only if page is also used");
    }
    if (page != null && perPage == null) {
      this.perPage = SearchConstants.PER_PAGE_DEFAULT;
    }
  }
}
