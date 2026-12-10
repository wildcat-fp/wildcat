package io.github.wildcat.fp.laws.typeclasses.core;

import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind2;
import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.FlatMap2;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

public interface FlatMap2Laws<For extends FlatMap2.k> extends Apply2Laws<For> {
    @Override
    FlatMap2<For> instance();

    @Test
    default void flatMapALeftIdentity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        flatMapALeftIdentity(ints, Objects::toString);
    }

    default <A extends @NonNull Object, B extends @NonNull Object, C extends @NonNull Object> void flatMapALeftIdentity(
            final Arbitrary<A> arbitrary,
            final NonNullFunction<? super A, ? extends @NonNull C> f) {
        final FlatMap2<For> instance = instance();

        final CheckResult checkResult = Property.def("flatMapA left identity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind2<For, A, B> pure = unitA(a);
                    final NonNullFunction<? super A, ? extends Kind2<For, C, B>> fixedF = t -> unitA(f.apply(t));

                    final Kind2<For, C, B> mapped = instance.flatMapA(pure, fixedF);
                    final Kind2<For, C, B> applied = fixedF.apply(a);

                    verifyEquals(mapped, applied);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void flatMapBLeftIdentity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        flatMapBLeftIdentity(ints, Objects::toString);
    }

    default <A extends @NonNull Object, B extends @NonNull Object, C extends @NonNull Object> void flatMapBLeftIdentity(
            final Arbitrary<B> arbitrary,
            final NonNullFunction<? super B, ? extends @NonNull C> f) {
        final FlatMap2<For> instance = instance();

        final CheckResult checkResult = Property.def("flatMapB left identity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind2<For, A, B> pure = unitB(a);
                    final NonNullFunction<? super B, ? extends Kind2<For, A, C>> fixedF = t -> unitB(f.apply(t));

                    final Kind2<For, A, C> mapped = instance.flatMapB(pure, fixedF);
                    final Kind2<For, A, C> applied = fixedF.apply(a);

                    verifyEquals(mapped, applied);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void flatMapARightIdentity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        flatMapARightIdentity(ints);
    }

    default <A extends @NonNull Object, B extends @NonNull Object> void flatMapARightIdentity(final Arbitrary<A> arbitrary) {
        final FlatMap2<For> instance = instance();

        final CheckResult checkResult = Property.def("flatMapA right identity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind2<For, A, B> pureInstance = unitA(a);

                    final NonNullFunction<? super A, ? extends Kind2<For, A, B>> pureFn = this::unitA;
                    final Kind2<For, A, B> mapped = instance.flatMapA(pureInstance, pureFn);

                    verifyEquals(pureInstance, mapped);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void flatMapBRightIdentity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        flatMapBRightIdentity(ints);
    }

    default <A extends @NonNull Object, B extends @NonNull Object> void flatMapBRightIdentity(final Arbitrary<B> arbitrary) {
        final FlatMap2<For> instance = instance();

        final CheckResult checkResult = Property.def("flatMapA right identity")
                .forAll(arbitrary)
                .suchThat(b -> {
                    final Kind2<For, A, B> pureInstance = unitB(b);

                    final NonNullFunction<? super B, ? extends Kind2<For, A, B>> pureFn = this::unitB;
                    final Kind2<For, A, B> mapped = instance.flatMapB(pureInstance, pureFn);

                    verifyEquals(pureInstance, mapped);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void flatMapAAssociativity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();

        final NonNullFunction<Integer, String> f = Objects::toString;
        final NonNullFunction<String, Kind2<For, List<Integer>, String>> g = s -> unitA(s.chars().boxed().toList());
        flatMapAAssociativity(ints, f, g);
    }

    default <A extends @NonNull Object, B extends @NonNull Object, C extends @NonNull Object, D extends @NonNull Object> void flatMapAAssociativity(
            final Arbitrary<A> arbitrary,
            final NonNullFunction<? super A, ? extends C> f,
            final NonNullFunction<? super C, ? extends Kind2<For, D, B>> g) {
        final FlatMap2<For> instance = instance();

        final CheckResult checkResult = Property.def("flatMapA associativity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind2<For, A, B> pureA = unitA(a);
                    final NonNullFunction<? super A, ? extends Kind2<For, C, B>> fixedF = t -> unitA(f.apply(t));

                    final NonNullFunction<? super A, ? extends Kind2<For, D, B>> composed = x -> g.compose(f).apply(x);
                    final Kind2<For, D, B> mapped = instance.flatMapA(pureA, composed);

                    final Kind2<For, C, B> appliedF = fixedF.apply(a);
                    final Kind2<For, D, B> appliedG = instance.flatMapA(appliedF, g);

                    verifyEquals(mapped, appliedG);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void flatMapBAssociativity() {
        final Arbitrary<Integer> ints = Arbitrary.integer();

        final NonNullFunction<Integer, String> f = Objects::toString;
        final NonNullFunction<String, Kind2<For, String, List<Integer>>> g = s -> unitB(s.chars().boxed().toList());
        flatMapBAssociativity(ints, f, g);
    }

    default <A extends @NonNull Object, B extends @NonNull Object, C extends @NonNull Object, D extends @NonNull Object> void flatMapBAssociativity(
            final Arbitrary<B> arbitrary,
            final NonNullFunction<? super B, ? extends C> f,
            final NonNullFunction<? super C, ? extends Kind2<For, A, D>> g) {
        final FlatMap2<For> instance = instance();

        final CheckResult checkResult = Property.def("flatMapB associativity")
                .forAll(arbitrary)
                .suchThat(a -> {
                    final Kind2<For, A, B> pureA = unitB(a);
                    final NonNullFunction<? super B, ? extends Kind2<For, A, C>> fixedF = t -> unitB(f.apply(t));

                    final NonNullFunction<? super B, ? extends Kind2<For, A, D>> composed = x -> g.compose(f).apply(x);
                    final Kind2<For, A, D> mapped = instance.flatMapB(pureA, composed);

                    final Kind2<For, A, C> appliedF = fixedF.apply(a);
                    final Kind2<For, A, D> appliedG = instance.flatMapB(appliedF, g);

                    verifyEquals(mapped, appliedG);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }
}
