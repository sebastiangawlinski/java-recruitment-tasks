package pl.recruitment.devicetracker.common;

import org.springframework.data.domain.Slice;

import java.util.List;
import java.util.function.Function;

/**
 * Strona wyników bez łącznej liczby elementów – klient przechodzi dalej, dopóki {@code hasNext} jest true.
 */
public record SliceResponse<T>(List<T> content, int page, int size, boolean hasNext) {

    public static <S, T> SliceResponse<T> from(Slice<S> slice, Function<S, T> mapper) {
        return new SliceResponse<>(
                slice.getContent().stream().map(mapper).toList(),
                slice.getNumber(),
                slice.getSize(),
                slice.hasNext());
    }
}
