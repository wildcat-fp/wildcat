package io.github.wildcat.fp.laws.typeclasses.core;

import org.jspecify.annotations.NonNull;

import io.github.wildcat.fp.hkt.Kind;
import io.github.wildcat.fp.laws.LawsTest;
import io.github.wildcat.fp.typeclasses.core.Monad;

@LawsTest 
public interface MonadLaws<For extends Monad.k> extends ApplicativeLaws<For>, FlatMapLaws<For> {
    @Override
    Monad<For> instance();

    @Override
    default <T extends @NonNull Object> Kind<For, T> unit(final T a) {
        return instance().pure(a);
    }
}
