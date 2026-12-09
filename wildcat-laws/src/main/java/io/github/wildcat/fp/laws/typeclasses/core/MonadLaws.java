package io.github.wildcat.fp.laws.typeclasses.core;

import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind;
import io.github.wildcat.fp.laws.LawsTest;
import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.Monad;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

@LawsTest 
public interface MonadLaws<For extends Monad.k> extends ApplicativeLaws<For> {
    @Override
    Monad<For> instance();

    @Override
    default <T extends @NonNull Object> Kind<For, T> unit(final T a) {
        return instance().pure(a);
    }

    @Test
    default void monadLeftIdentity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        monadLeftIdentity(ints, Objects::toString);
    }

    default <T extends @NonNull Object, U extends @NonNull Object> void monadLeftIdentity(
            final Arbitrary<T> arbitrary,
            final NonNullFunction<? super T, ? extends @NonNull U> f) {
        final Monad<For> instance = instance();

        final CheckResult checkResult = Property.def("monad left identity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind<For, T> pure = unit(a);
                    final NonNullFunction<? super T, ? extends Kind<For, U>> fixedF = t -> instance.pure(f.apply(t));

                    final Kind<For, U> mapped = instance.flatMap(pure, fixedF);
                    final Kind<For, U> applied = fixedF.apply(a);

                    verifyEquals(mapped, applied);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void monadRightIdentity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        monadRightIdentity(ints);
    }

    default <T extends @NonNull Object> void monadRightIdentity(final Arbitrary<T> arbitrary) {
        final Monad<For> instance = instance();

        final CheckResult checkResult = Property.def("monad right identity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind<For, T> pureInstance = unit(a);

                    final NonNullFunction<? super T, ? extends Kind<For, T>> pureFn = t -> instance.pure(t);
                    final Kind<For, T> mapped = instance.flatMap(pureInstance, pureFn);

                    verifyEquals(pureInstance, mapped);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void monadFlatMapAssociativity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();

        final NonNullFunction<Integer, String> f = Objects::toString;
        final NonNullFunction<String, Kind<For, List<Integer>>> g = s -> unit(s.chars().boxed().toList());
        monadFlatMapAssociativity(
                ints,
                f,
                g);
    }

    default <T extends @NonNull Object, U extends @NonNull Object, V extends @NonNull Object> void monadFlatMapAssociativity(
            final Arbitrary<T> arbitrary,
            final NonNullFunction<? super T, ? extends U> f,
            final NonNullFunction<? super U, ? extends Kind<For, V>> g) {
        final Monad<For> instance = instance();

        final CheckResult checkResult = Property.def("monad right identity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind<For, T> pureA = unit(a);
                    final NonNullFunction<? super T, ? extends Kind<For, U>> fixedF = t -> instance.pure(f.apply(t));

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
