package edu.sst.peertutoringexchange.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class InputRules {
    private InputRules() {}

    static String text(String value, String field, int maxLength) {
        if (value == null || value.isBlank() || value.length() > maxLength) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must be non-blank and at most " + maxLength + " characters");
        }
        return value.trim();
    }

    static String email(String value) {
        return text(value, "email", 254).toLowerCase(Locale.ROOT);
    }

    static Set<String> tags(List<String> values) {
        if (values == null || values.size() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tags must contain at most 50 values");
        }
        Set<String> result = new LinkedHashSet<>();
        for (String tag : values) {
            result.add(text(tag, "tag", 80).toLowerCase(Locale.ROOT));
        }
        return result;
    }

    static String searchTag(String tag) {
        return text(tag, "tag", 80);
    }

    static void requireId(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID must be positive");
        }
    }
}
