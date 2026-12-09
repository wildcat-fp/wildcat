package io.github.wildcat.fp.laws.typeclasses.core;

import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.fns.nonnull.NonNullBiFunction;
import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind2;
import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.Apply2;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

public interface Apply2Laws<For extends Apply2.k> extends Functor2Laws<For> {
    @Override
    Apply2<For> instance();

    @Test
    default void apply2ApAAssociativeComposition() {
        final Arbitrary<Kind2<For, Integer, String>> arbitrary = Arbitrary.integer().map(this::unitA);
        apply2ApAAssociativeComposition(
                arbitrary,
                Objects::toString,
                String::length);
    }

    default <A extends @NonNull Object, B extends @NonNull Object, U extends @NonNull Object, V extends @NonNull Object> void apply2ApAAssociativeComposition(
            final Arbitrary<Kind2<For, A, B>> arbitrary,
            final NonNullFunction<? super A, ? extends U> ab,
            final NonNullFunction<? super U, ? extends V> bc) {
        // Given
        final Apply2<For> instance = instance();
        final Kind2<For, NonNullFunction<? super A, ? extends U>, B> fab = unitA(ab);
        final Kind2<For, NonNullFunction<? super U, ? extends V>, B> fbc = unitA(bc);

        final CheckResult checkResult = Property.def("apply2 apA associative composition")
                .forAll(arbitrary)
                .suchThat(unit -> {

                    // Intermediate values for left-hand side
                    final Kind2<For, U, B> u = instance.apA(unit, fab); // ap(fa, fab)
                    final Kind2<For, V, B> lhs = instance.apA(u, fbc); // ap(ap(fa, fab), fbc)

                    // Intermediate value for right-hand side
                    final NonNullBiFunction<@NonNull NonNullFunction<? super U, ? extends V>, @NonNull NonNullFunction<? super A, ? extends U>, @NonNull NonNullFunction<? super A, ? extends V>> composed = NonNullFunction::compose;
                    final Kind2<For, NonNullFunction<? super A, ? extends V>, B> v = instance.mapA(fab,
                            t -> composed.apply(bc, t)); // map(fab,
                    // composed(bc))
                    final Kind2<For, V, B> rhs = instance.apA(unit, v); // ap(fa, map(fab, composed(bc)))

                    // Assertion
                    verifyEquals(lhs, rhs); // ap(ap(fa, fab), fbc) == ap(fa, map(fab, composed(bc)))
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void apply2ApBAssociativeComposition() {
        final Arbitrary<Kind2<For, Integer, String>> arbitrary = Arbitrary.integer().map(this::unitA);
        apply2ApBAssociativeComposition(
                arbitrary,
                Objects::toString,
                String::length);
    }

    default <A extends @NonNull Object, B extends @NonNull Object, U extends @NonNull Object, V extends @NonNull Object> void apply2ApBAssociativeComposition(
            final Arbitrary<Kind2<For, A, B>> arbitrary,
            final NonNullFunction<? super B, ? extends U> ab,
            final NonNullFunction<? super U, ? extends V> bc) {
        // Given
        final Apply2<For> instance = instance();
        final Kind2<For, A, NonNullFunction<? super B, ? extends U>> fab = unitB(ab);
        final Kind2<For, A, NonNullFunction<? super U, ? extends V>> fbc = unitB(bc);

        final CheckResult checkResult = Property.def("apply2 apB associative composition")
                .forAll(arbitrary)
                .suchThat(unit -> {

                    // Intermediate values for left-hand side
                    final Kind2<For, A, U> u = instance.apB(unit, fab); // ap(fa, fab)
                    final Kind2<For, A, V> lhs = instance.apB(u, fbc); // ap(ap(fa, fab), fbc)

                    // Intermediate value for right-hand side
                    final NonNullBiFunction<@NonNull NonNullFunction<? super U, ? extends V>, @NonNull NonNullFunction<? super B, ? extends U>, @NonNull NonNullFunction<? super B, ? extends V>> composed = NonNullFunction::compose;
                    final Kind2<For, A, NonNullFunction<? super B, ? extends V>> v = instance.mapB(fab,
                            t -> composed.apply(bc, t)); // map(fab,
                    // composed(bc))
                    final Kind2<For, A, V> rhs = instance.apB(unit, v); // ap(fa, map(fab, composed(bc)))

                    // Assertion
                    verifyEquals(lhs, rhs); // ap(ap(fa, fab), fbc) == ap(fa, map(fab, composed(bc)))
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }
}
