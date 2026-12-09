package io.github.wildcat.fp.laws.typeclasses.core;

import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind;
import io.github.wildcat.fp.laws.LawsTest;
import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.Applicative;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

@LawsTest 
public interface ApplicativeLaws<For extends Applicative.k> extends ApplyLaws<For> {
    @Override
    Applicative<For> instance();

    @Test
    default void applicativePureIdentity() {
        final Arbitrary<Kind<For, Integer>> ints = Arbitrary.integer().map(this::unit);
        applicativePureIdentity(ints);
    }

    default <T extends @NonNull Object> void applicativePureIdentity(final Arbitrary<Kind<For, T>> arbitrary) {
        final Applicative<For> instance = instance();
        final Kind<For, NonNullFunction<? super T, ? extends T>> pureId = instance.pure(NonNullFunction.identity());

        final CheckResult checkResult = Property.def("applicative pure identity")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind<For, T> applied = instance.ap(unit, pureId);
                    verifyEquals(unit, applied);
                    return true;
                })
                .check();
        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void applicativeHomomorphism() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        applicativeHomomorphism(ints, Objects::toString);
    }

    default <T extends @NonNull Object, U extends @NonNull Object> void applicativeHomomorphism(
            final Arbitrary<T> arbitrary,
            final NonNullFunction<? super T, ? extends @NonNull U> f) {
        final Applicative<For> instance = instance();

        final CheckResult checkResult = Property.def("applicative homomorphism")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind<For, U> lhs = instance.ap(instance.pure(unit), instance.pure(f));
                    final Kind<For, U> rhs = instance.pure(f.apply(unit));
                    verifyEquals(lhs, rhs);
                    return true;
                })
                .check();
        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test 
    default void applicativeInterchange() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        applicativeInterchange(ints, Objects::toString);
    }

    default <T extends @NonNull Object, U extends @NonNull Object> void applicativeInterchange(
            final Arbitrary<T> arbitrary,
            final NonNullFunction<? super T, ? extends U> f) {
        final Applicative<For> instance = instance();

        final CheckResult checkResult = Property.def("applicative interchange")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind<For, T> fa = instance.pure(unit);
                    final Kind<For, U> lhs = instance.ap(fa, instance.pure(f));

                    final Kind<For, NonNullFunction<? super @NonNull NonNullFunction<? super T, ? extends U>, ? extends U>> v = instance
                            .pure(ff -> ff.apply(unit));

                    final Kind<For, U> rhs = instance.ap(instance.pure(f), v);
                    verifyEquals(lhs, rhs);
                    return true;
                })
                .check();
        PropertyTestUtils.assertSatisfied(checkResult);
    }
}
