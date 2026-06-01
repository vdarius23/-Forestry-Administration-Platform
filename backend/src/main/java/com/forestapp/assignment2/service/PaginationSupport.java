package com.forestapp.assignment2.service;

import com.forestapp.assignment2.dto.PagedResponse;
import com.forestapp.assignment2.exception.ApiException;
import java.util.Collections;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class PaginationSupport {

  public <T> PagedResponse<T> paginate(List<T> items, int page, int size) {
    if (page < 1) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Page must be at least 1.");
    }
    if (size < 1 || size > 250) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Page size must be between 1 and 250.");
    }

    int totalItems = items.size();
    int totalPages = Math.max(1, (int) Math.ceil(totalItems / (double) size));
    if (page > totalPages) {
      return PagedResponse.<T>builder()
          .items(Collections.<T>emptyList())
          .page(page)
          .size(size)
          .totalItems(totalItems)
          .totalPages(totalPages)
          .build();
    }

    int fromIndex = Math.max(0, (page - 1) * size);
    int toIndex = Math.min(items.size(), fromIndex + size);
    return PagedResponse.<T>builder()
        .items(items.subList(fromIndex, toIndex))
        .page(page)
        .size(size)
        .totalItems(totalItems)
        .totalPages(totalPages)
        .build();
  }
}
