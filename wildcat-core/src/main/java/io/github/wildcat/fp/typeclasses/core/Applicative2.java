package io.github.wildcat.fp.typeclasses.core;

import org.checkerframework.checker.nullness.qual.NonNull;

import io.github.wildcat.fp.hkt.Kind2;

public interface Applicative2<For extends Applicative2.k> extends Apply2<For> {

    <A extends @NonNull Object, B extends @NonNull Object> Kind2<For, A, B> pureA(final A value);

    <A extends @NonNull Object, B extends @NonNull Object> Kind2<For, A, B> pureB(final B value);

    interface k extends Apply2.k {}
}
