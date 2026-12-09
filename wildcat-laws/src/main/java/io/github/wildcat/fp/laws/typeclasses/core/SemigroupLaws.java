package io.github.wildcat.fp.laws.typeclasses.core;

import org.assertj.core.api.Assertions;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.laws.LawsTest;
import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.Semigroup;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

@LawsTest
public interface SemigroupLaws<T extends @NonNull Object> {

    Semigroup<T> instance();

    Arbitrary<T> newArbitrary();

    @Test
    default void associativity() {
        final Arbitrary<T> a = newArbitrary();
        final Arbitrary<T> b = newArbitrary();
        final Arbitrary<T> c = newArbitrary();

        associativity(a, b, c);
    }

    default void associativity(final Arbitrary<T> arbitraryA, final Arbitrary<T> arbitraryB,
            final Arbitrary<T> arbitraryC) {
        final Semigroup<T> semigroup = instance();

        final CheckResult checkResult = Property.def("semigroup associativity")
                .forAll(arbitraryA, arbitraryB, arbitraryC)
                .suchThat((a, b, c) -> {
                    Assertions.assertThat(semigroup.combine(semigroup.combine(a, b), c))
                            .isEqualTo(
                                    semigroup.combine(a, semigroup.combine(b, c)));
                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }
}
