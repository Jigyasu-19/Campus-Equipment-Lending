package edu.sst.campusequipmentlending.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.function.Function;
import java.util.function.LongSupplier;

final class DatabasePages {

	private DatabasePages() {
	}

	static <T> Page<T> fetch(int page, int size, LongSupplier count, Function<Pageable, Page<T>> query) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
		// JPA accepts only integer offsets. An offset beyond that limit is normally an empty page.
		if (pageable.getOffset() > Integer.MAX_VALUE) {
			long total = count.getAsLong();
			if (pageable.getOffset() >= total) {
				return new PageImpl<>(List.of(), pageable, total);
			}
		}
		return query.apply(pageable);
	}
}
