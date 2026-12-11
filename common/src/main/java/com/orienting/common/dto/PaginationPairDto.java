package com.orienting.common.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.function.Function;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PaginationPairDto<T> {
    private Integer totalPagesCount;
    private List<T> objects;

    public <R> PaginationPairDto<R> map(Function<T, R> mapper) {
        return new PaginationPairDto<>(totalPagesCount, objects.stream().map(mapper).toList());
    }
}
