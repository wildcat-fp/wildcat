package io.github.wildcat.fp.laws.typeclasses.core;

import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind2;
import io.github.wildcat.fp.laws.LawsTest;
import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.Functor2;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

@LawsTest
public interface Functor2Laws<For extends Functor2.k> {

    Functor2<For> instance();

    <A extends @NonNull Object, B extends @NonNull Object> Kind2<For, A, B> unitA(final A a);

    <A extends @NonNull Object, B extends @NonNull Object> Kind2<For, A, B> unitB(final B b);

    <A extends @NonNull Object, B extends @NonNull Object> void verifyEquals(final Kind2<For, A, B> a,
            final Kind2<For, A, B> b);

    @Test
    default void functorMapAIdentity() {
        final Arbitrary<Kind2<For, String, Integer>> arbitrary = PropertyTestUtils.arbitraryStrings().map(this::unitA);
        functorMapAIdentity(arbitrary);
    }

    default <A extends @NonNull Object, B extends @NonNull Object> void functorMapAIdentity(
            final Arbitrary<Kind2<For, A, B>> arbitrary) {
        final Functor2<For> functor = instance();

        final CheckResult checkResult = Property.def("functor2 mapA identity")
                .forAll(arbitrary)
                .suchThat(u -> {
                    verifyEquals(functor.mapA(u, NonNullFunction.identity()), u);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void functorMapBIdentity() {
        final Arbitrary<Kind2<For, String, Integer>> arbitrary = Arbitrary.integer().map(this::unitB);
        functorMapBIdentity(arbitrary);
    }

    default <A extends @NonNull Object, B extends @NonNull Object> void functorMapBIdentity(
            final Arbitrary<Kind2<For, A, B>> arbitrary) {
        final Functor2<For> functor = instance();

        final CheckResult checkResult = Property.def("functor2 mapB identity")
                .forAll(arbitrary)
                .suchThat(u -> {
                    verifyEquals(functor.mapB(u, NonNullFunction.identity()), u);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void functorMapAComposition() {
        final Arbitrary<Kind2<For, String, Integer>> arbitrary = PropertyTestUtils.arbitraryStrings().map(this::unitA);

        final NonNullFunction<String, char[]> f = String::toCharArray;
        final NonNullFunction<char[], Integer> g = c -> c.length;

        functorMapAComposition(arbitrary, f, g);
    }

    default <A extends @NonNull Object, B extends @NonNull Object, U extends @NonNull Object, V extends @NonNull Object> void functorMapAComposition(
            final Arbitrary<Kind2<For, A, B>> arbitrary,
            final NonNullFunction<? super A, ? extends U> ab,
            final NonNullFunction<? super U, ? extends V> bc) {
        final Functor2<For> functor = instance();

        final CheckResult checkResult = Property.def("functor2 mapA composition")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind2<For, U, B> mapped = functor.mapA(unit, ab);

                    final Kind2<For, V, B> mappedLen = functor.mapA(mapped, bc);

                    final Kind2<For, V, B> composed = functor.mapA(unit, ab.andThen(bc));

                    verifyEquals(mappedLen, composed);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void functorMapBComposition() {
        final Arbitrary<Kind2<For, String, Integer>> arbitrary = Arbitrary.integer().map(this::unitB);

        final NonNullFunction<Integer, String> f = Objects::toString;
        final NonNullFunction<String, byte[]> g = String::getBytes;

        functorMapBComposition(arbitrary, f, g);
    }

    default <A extends @NonNull Object, B extends @NonNull Object, U extends @NonNull Object, V extends @NonNull Object> void functorMapBComposition(
            final Arbitrary<Kind2<For, A, B>> arbitrary,
            final NonNullFunction<? super B, ? extends U> ab,
            final NonNullFunction<? super U, ? extends V> bc) {
        final Functor2<For> functor = instance();

        final CheckResult checkResult = Property.def("functor2 mapB composition")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind2<For, A, U> mapped = functor.mapB(unit, ab);

                    final Kind2<For, A, V> mappedLen = functor.mapB(mapped, bc);

                    final Kind2<For, A, V> composed = functor.mapB(unit, ab.andThen(bc));

                    verifyEquals(mappedLen, composed);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }
}
