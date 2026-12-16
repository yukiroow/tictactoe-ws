package com.svi.util;

import java.util.ArrayList;
import java.util.List;

public final class Pagination {
    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_LIMIT = 10;

    private Pagination() {
    }

    public static <T> List<T> page(List<T> items, int page, int limit) {
        if (page < 1 || limit < 1) {
            throw new IllegalArgumentException("page and limit must be at least 1");
        }
        long from = (long) (page - 1) * limit;
        if (from >= items.size()) {
            return new ArrayList<>();
        }
        long to = Math.min(from + limit, items.size());
        return new ArrayList<>(items.subList((int) from, (int) to));
    }
}
