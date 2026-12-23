package edu.sst.independentmakersmarketplace.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.function.Function;

final class PageQueries {

    private static final Sort BY_ID = Sort.by("id").ascending();

    private PageQueries() {}

    static <T> Page<T> fetch(int page, int size, Function<Pageable, Page<T>> query) {
        Pageable requested = PageRequest.of(page, size, BY_ID);
        if (requested.getOffset() <= Integer.MAX_VALUE) {
            return query.apply(requested);
        }
        long total = query.apply(PageRequest.of(0, 1, BY_ID)).getTotalElements();
        return new PageImpl<>(List.of(), requested, total);
    }
}
