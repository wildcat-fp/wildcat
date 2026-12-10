package io.github.wildcat.fp.laws.typeclasses.core;

import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind2;
import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.Applicative2;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

public interface Applicative2Laws<For extends Applicative2.k> extends Apply2Laws<For> {
    @Override
    Applicative2<For> instance();

    @Test
    default void applicative2PureAIdentity() {
        final Arbitrary<Kind2<For, Integer, String>> ints = Arbitrary.integer().map(this::unitA);
        applicative2PureAIdentity(ints);
    }

    default <A extends @NonNull Object, B extends @NonNull Object> void applicative2PureAIdentity(
            final Arbitrary<Kind2<For, A, B>> arbitrary) {
        final Applicative2<For> instance = instance();
        final Kind2<For, NonNullFunction<? super A, ? extends A>, B> pureId = instance
                .pureA(NonNullFunction.identity());

        final CheckResult checkResult = Property.def("applicative2 pureA identity")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind2<For, A, B> applied = instance.apA(unit, pureId);
                    verifyEquals(unit, applied);
                    return true;
                })
                .check();
        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void applicative2PureBIdentity() {
        final Arbitrary<Kind2<For, Integer, String>> ints = Arbitrary.integer().map(this::unitA);
        applicative2PureBIdentity(ints);
    }

    default <A extends @NonNull Object, B extends @NonNull Object> void applicative2PureBIdentity(
            final Arbitrary<Kind2<For, A, B>> arbitrary) {
        final Applicative2<For> instance = instance();
        final Kind2<For, A, NonNullFunction<? super B, ? extends B>> pureId = instance
                .pureB(NonNullFunction.identity());

        final CheckResult checkResult = Property.def("applicative2 pureB identity")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind2<For, A, B> applied = instance.apB(unit, pureId);
                    verifyEquals(unit, applied);
                    return true;
                })
                .check();
        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void applicative2HomomorphismA() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        applicative2HomomorphismA(ints, Objects::toString);
    }

    default <A extends @NonNull Object, B extends @NonNull Object, C extends @NonNull Object> void applicative2HomomorphismA(
            final Arbitrary<A> arbitrary,
            final NonNullFunction<? super A, ? extends @NonNull C> f) {
        final Applicative2<For> instance = instance();

        final CheckResult checkResult = Property.def("applicative2 homomorphism A")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind2<For, C, B> lhs = instance.apA(instance.pureA(unit), instance.pureA(f));
                    final Kind2<For, C, B> rhs = instance.pureA(f.apply(unit));
                    verifyEquals(lhs, rhs);
                    return true;
                })
                .check();
        PropertyTestUtils.assertSatisfied(checkResult);
    }

    default <A extends @NonNull Object, B extends @NonNull Object, C extends @NonNull Object> void applicative2HomomorphismB(
            final Arbitrary<B> arbitrary,
            final NonNullFunction<? super B, ? extends @NonNull C> f) {
        final Applicative2<For> instance = instance();

        final CheckResult checkResult = Property.def("applicative2 homomorphism B")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind2<For, A, C> lhs = instance.apB(instance.pureB(unit), instance.pureB(f));
                    final Kind2<For, A, C> rhs = instance.pureB(f.apply(unit));
                    verifyEquals(lhs, rhs);
                    return true;
                })
                .check();
        PropertyTestUtils.assertSatisfied(checkResult);
    }

    @Test
    default void applicative2InterchangeA() {
        final Arbitrary<Integer> ints = Arbitrary.integer();
        applicative2InterchangeA(ints, Objects::toString);
    }

    default <A extends @NonNull Object, B extends @NonNull Object> void applicative2InterchangeA(
            final Arbitrary<A> arbitrary,
            final NonNullFunction<? super A, ? extends B> f) {
        final Applicative2<For> instance = instance();

        final CheckResult checkResult = Property.def("applicative2 interchange A")
                .forAll(arbitrary)
                .suchThat(unit -> {
                    final Kind2<For, A, B> fa = instance.pureA(unit);
                    final Kind2<For, B, B> lhs = instance.apA(fa, instance.pureA(f));

                    final Kind2<For, NonNullFunction<? super @NonNull NonNullFunction<? super A, ? extends B>, ? extends B>, B> v = instance
                            .pureA(ff -> ff.apply(unit));

                    final Kind2<For, B, B> rhs = instance.apA(instance.pureA(f), v);
                    verifyEquals(lhs, rhs);
                    return true;
                })
                .check();
        PropertyTestUtils.assertSatisfied(checkResult);
    }
}
