package io.github.wildcat.fp.laws.typeclasses.core;

import static io.github.wildcat.fp.laws.vavr.PropertyTestUtils.toPredicate;

import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind;
import io.github.wildcat.fp.laws.LawsTest;
import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.Functor;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

@LawsTest 
public interface FunctorLawsVavr<For extends Functor.k> {

    Functor<For> instance();

    <U extends @NonNull Object> Kind<For, U> unit(final U a);

    <A extends @NonNull Object> void verifyEquals(final Kind<For, A> a, final Kind<For, A> b);

    @Test
    default void functorMapIdentity() {
        final Arbitrary<Kind<For, Integer>> ints = Arbitrary.integer().map(this::unit);
        functorMapIdentity(ints);
    }

    default <T extends @NonNull  Object> void functorMapIdentity(final Arbitrary<Kind<For, T>> arbitrary) {
        final Functor<For> functor = instance();

        final CheckResult checkResult = Property.def("functor map identity")
                .forAll(arbitrary)
                .suchThat(u -> toPredicate(() -> verifyEquals(functor.map(u, NonNullFunction.identity()), u)))
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void functorComposition() {
        Arbitrary<Kind<For, Integer>> ints = Arbitrary.integer().map(this::unit);
        functorComposition(
            ints,
            Objects::toString,
            String::length
        );
    }

    default <
        T extends @NonNull Object,
        U extends @NonNull Object,
        V extends @NonNull Object> void functorComposition(
            final Arbitrary<Kind<For, T>> arbitrary,
            final NonNullFunction<? super T, ? extends U> ab,
            final NonNullFunction<? super U, ? extends V> bc
        ) {
        final Functor<For> functor = instance();

        final CheckResult checkResult = Property.def("functor composition")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind<For, U> mapped = functor.map(unit, ab);

                    final Kind<For, V> mappedLen = functor.map(mapped, bc);

                    final Kind<For, V> composed = functor.map(unit, ab.andThen(bc));

                    verifyEquals(mappedLen, composed);
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }
}