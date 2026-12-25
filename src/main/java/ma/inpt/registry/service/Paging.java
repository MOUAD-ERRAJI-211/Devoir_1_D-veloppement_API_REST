package ma.inpt.registry.service;

import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.model.Ids;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.function.Function;

/** Pagination commune : page >= 0 (0 = premiere page), 5 <= limit <= 50, 20 par defaut. */
public final class Paging {

    public static final int DEFAULT_LIMIT = 20;
    public static final int MIN_LIMIT = 5;
    public static final int MAX_LIMIT = 50;

    private Paging() {
    }

    /** Tri par date decroissante (le plus recent d'abord). */
    public static Pageable byDateDesc(int page, int limit, String dateField) {
        check(page, limit);
        return PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, dateField));
    }

    public static Pageable unsorted(int page, int limit) {
        check(page, limit);
        return PageRequest.of(page, limit);
    }

    public static <E, V> PageResponse<V> toResponse(Page<E> page, Function<E, V> mapper) {
        return new PageResponse<>(page.getContent().stream().map(mapper).toList(),
                page.getTotalElements(), page.getNumber(), page.getSize());
    }

    private static void check(int page, int limit) {
        if (page < 0 || limit < MIN_LIMIT || limit > MAX_LIMIT) {
            throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "page must be >= 0 and limit between 5 and 50");
        }
    }

    /** Un id de l'URL doit faire 24 caracteres hexadecimaux, sinon PARAMS_NOT_VALID. */
    public static void checkId(String id) {
        if (!Ids.isValid(id)) {
            throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "invalid id '" + id + "'");
        }
    }
}
