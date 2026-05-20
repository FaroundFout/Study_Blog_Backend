package com.example.studyblog.common.util;

import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.function.Supplier;

public final class BeanCopyUtils {

    private BeanCopyUtils() {
    }

    public static <S, T> T copy(S source, Supplier<T> supplier) {
        if (source == null) {
            return null;
        }
        T target = supplier.get();
        BeanUtils.copyProperties(source, target);
        return target;
    }

    public static <S, T> List<T> copyList(List<S> sourceList, Supplier<T> supplier) {
        return sourceList.stream().map(item -> copy(item, supplier)).toList();
    }
}
