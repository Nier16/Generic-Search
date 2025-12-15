package com.example.resource.genericsearcher.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CustomHeaders {
    X_TOTAL_RESULT, X_TOTAL_PAGE, X_ACTUAL_PAGE, X_PREV_PAGE, X_NEXT_PAGE, X_PAGE_SIZE;;
}
