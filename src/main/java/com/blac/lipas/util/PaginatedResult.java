package com.blac.lipas.util;

import java.util.Collections;
import java.util.List;

public class PaginatedResult<T> {
    private final List<T> items;
    private final int page;
    private final int pageSize;
    private final int totalCount;

    public PaginatedResult(List<T> items, int page, int pageSize, int totalCount) {
        this.items = items == null ? Collections.<T>emptyList() : items;
        this.page = Math.max(1, page);
        this.pageSize = Math.max(1, pageSize);
        this.totalCount = Math.max(0, totalCount);
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public int getTotalPages() {
        return totalCount == 0 ? 1 : (int) Math.ceil((double) totalCount / pageSize);
    }

    public boolean isHasPrevious() {
        return page > 1;
    }

    public boolean isHasNext() {
        return page < getTotalPages();
    }
}
