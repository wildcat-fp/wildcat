package io.github.wildcat.fp.laws.typeclasses.core;

import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.fns.nonnull.NonNullBiFunction;
import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind;
import io.github.wildcat.fp.laws.LawsTest;
import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.Apply;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

@LawsTest 
public interface ApplyLawsVavr<For extends Apply.k> extends FunctorLawsVavr<For> {
    @Override
    Apply<For> instance();

    @Test 
    default void applyAssociativeComposition() {
        final Arbitrary<Kind<For, Integer>> arbitrary = Arbitrary.integer().map(this::unit);
        applyAssociativeComposition(
                arbitrary,
                Objects::toString,
                String::length);
    }

    default <T extends @NonNull Object, U extends @NonNull Object, V extends @NonNull Object> void applyAssociativeComposition(
            final Arbitrary<Kind<For, T>> arbitrary,
            final NonNullFunction<? super T, ? extends U> ab,
            final NonNullFunction<? super U, ? extends V> bc) {
        // Given
        final Apply<For> instance = instance();
        final Kind<For, NonNullFunction<? super T, ? extends U>> fab = unit(ab);
        final Kind<For, NonNullFunction<? super U, ? extends V>> fbc = unit(bc);

        final CheckResult checkResult = Property.def("apply associative composition")
                .forAll(arbitrary)
                .suchThat(unit -> {

                    // Intermediate values for left-hand side
                    final Kind<For, U> u = instance.ap(unit, fab); // ap(fa, fab)
                    final Kind<For, V> lhs = instance.ap(u, fbc); // ap(ap(fa, fab), fbc)

                    // Intermediate value for right-hand side
                    final NonNullBiFunction<@NonNull NonNullFunction<? super U, ? extends V>, @NonNull NonNullFunction<? super T, ? extends U>, @NonNull NonNullFunction<? super T, ? extends V>> composed = NonNullFunction::compose;
                    final Kind<For, NonNullFunction<? super T, ? extends V>> v = instance.map(fab,
                            t -> composed.apply(bc, t)); // map(fab,
                    // composed(bc))
                    final Kind<For, V> rhs = instance.ap(unit, v); // ap(fa, map(fab, composed(bc)))

                    // Assertion
                    verifyEquals(lhs, rhs); // ap(ap(fa, fab), fbc) == ap(fa, map(fab, composed(bc)))
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }
}
