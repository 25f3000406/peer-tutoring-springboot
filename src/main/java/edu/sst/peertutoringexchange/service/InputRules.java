package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

final class InputRules {
    private InputRules() {}

    static String text(String value, String field, int minimum, int maxLength) {
        String trimmed = value == null ? "" : value.strip();
        if (trimmed.length() < minimum || trimmed.length() > maxLength) {
            throw new InvalidRequestException(field + " must contain between " + minimum + " and " + maxLength + " characters");
        }
        return trimmed;
    }

    static String email(String value) {
        return text(value, "email", 1, 254).toLowerCase(Locale.ROOT);
    }

    static Set<String> tags(List<String> values) {
        if (values == null || values.size() > 10) {
            throw new InvalidRequestException("tags must contain at most 10 values");
        }
        Set<String> result = new LinkedHashSet<>();
        for (String tag : values) {
            result.add(text(tag, "tag", 1, 40).toLowerCase(Locale.ROOT));
        }
        return result;
    }

    static String searchTag(String tag) {
        return text(tag, "tag", 1, 40);
    }

    static <T> Page<T> fetchPage(int page, int size, Function<Pageable, Page<T>> query) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("Page must be nonnegative and size must be between 1 and 100");
        }
        Pageable requested = PageRequest.of(page, size, Sort.by("id"));
        if (requested.getOffset() <= Integer.MAX_VALUE) {
            return query.apply(requested);
        }

        // JPA accepts only int offsets. Use the same filtered query to obtain the total.
        long total = query.apply(PageRequest.of(0, 1, requested.getSort())).getTotalElements();
        return new PageImpl<>(List.of(), requested, total);
    }

    static void requireId(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException("ID must be positive");
        }
    }
}
