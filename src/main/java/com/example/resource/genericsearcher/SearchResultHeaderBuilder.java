package com.example.resource.genericsearcher;

import com.example.resource.genericsearcher.paging.SearchPaging;
import com.example.resource.genericsearcher.utils.CustomHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;


@Component
public class SearchResultHeaderBuilder {
    public ResponseEntity.BodyBuilder build(SearchPaging searchPaging, Long totalResult) {
        if (totalResult == 0) {
            return this.build(0L, 0, searchPaging.getPage(), 0, 0, searchPaging.getPerPage());
        }
        final int page = searchPaging.getPage();
        final int prevTmp = page > 1 ? page - 1 : 1;
        final int totalPages = (int) (totalResult / searchPaging.getPerPage()) + 1;
        final int next = page >= totalPages ? totalPages : page + 1;
        final int prev = Math.min(prevTmp, totalPages);
        return this.build(totalResult, totalPages, page, prev, next, searchPaging.getPerPage());
    }

    private ResponseEntity.BodyBuilder build(Long totalResult, int totalPages, int page, int prev, int next,
                                             int perPage) {
        return ResponseEntity.status(HttpStatus.OK)
                .header(CustomHeaders.X_TOTAL_RESULT.name(), String.valueOf(totalResult))
                .header(CustomHeaders.X_TOTAL_PAGE.name(), String.valueOf(totalPages))
                .header(CustomHeaders.X_ACTUAL_PAGE.name(), String.valueOf(page))
                .header(CustomHeaders.X_PREV_PAGE.name(), String.valueOf(prev))
                .header(CustomHeaders.X_NEXT_PAGE.name(), String.valueOf(next))
                .header(CustomHeaders.X_PAGE_SIZE.name(), String.valueOf(perPage));
    }
}
