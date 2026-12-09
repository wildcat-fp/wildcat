package io.github.wildcat.fp.laws.typeclasses.core;

import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind;
import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.FlatMap;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

public interface FlatMapLaws<For extends FlatMap.k> extends ApplyLaws<For> {
    @Override
    FlatMap<For> instance();

    @Test
    default void flatMapLeftIdentity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        flatMapLeftIdentity(ints, Objects::toString);
    }

    default <T extends @NonNull Object, U extends @NonNull Object> void flatMapLeftIdentity(
            final Arbitrary<T> arbitrary,
            final NonNullFunction<? super T, ? extends @NonNull U> f) {
        final FlatMap<For> instance = instance();

        final CheckResult checkResult = Property.def("flatMap left identity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind<For, T> pure = unit(a);
                    final NonNullFunction<? super T, ? extends Kind<For, U>> fixedF = t -> unit(f.apply(t));

                    final Kind<For, U> mapped = instance.flatMap(pure, fixedF);
                    final Kind<For, U> applied = fixedF.apply(a);

                    verifyEquals(mapped, applied);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void flatMapRightIdentity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        flatMapRightIdentity(ints);
    }

    default <T extends @NonNull Object> void flatMapRightIdentity(final Arbitrary<T> arbitrary) {
        final FlatMap<For> instance = instance();

        final CheckResult checkResult = Property.def("flatMap right identity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind<For, T> pureInstance = unit(a);

                    final NonNullFunction<? super T, ? extends Kind<For, T>> pureFn = this::unit;
                    final Kind<For, T> mapped = instance.flatMap(pureInstance, pureFn);

                    verifyEquals(pureInstance, mapped);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void flatMapAssociativity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();

        final NonNullFunction<Integer, String> f = Objects::toString;
        final NonNullFunction<String, Kind<For, List<Integer>>> g = s -> unit(s.chars().boxed().toList());
        flatMapAssociativity(
                ints,
                f,
                g);
    }

    default <T extends @NonNull Object, U extends @NonNull Object, V extends @NonNull Object> void flatMapAssociativity(
            final Arbitrary<T> arbitrary,
            final NonNullFunction<? super T, ? extends U> f,
            final NonNullFunction<? super U, ? extends Kind<For, V>> g) {
        final FlatMap<For> instance = instance();

        final CheckResult checkResult = Property.def("flatMap right identity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind<For, T> pureA = unit(a);
                    final NonNullFunction<? super T, ? extends Kind<For, U>> fixedF = t -> unit(f.apply(t));

                    final Kind<For, V> mapped = instance.flatMap(pureA, x -> g.compose(f).apply(x));

                    final Kind<For, U> appliedF = fixedF.apply(a);
                    final Kind<For, V> appliedG = instance.flatMap(appliedF, g);

                    verifyEquals(mapped, appliedG);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }
}
