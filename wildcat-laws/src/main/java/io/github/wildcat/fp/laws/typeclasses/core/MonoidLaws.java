package io.github.wildcat.fp.laws.typeclasses.core;

import org.assertj.core.api.Assertions;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.laws.vavr.PropertyTestUtils;
import io.github.wildcat.fp.typeclasses.core.Monoid;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Property;

public interface MonoidLaws<T extends @NonNull Object> extends SemigroupLaws<T> {
    @Override
    Monoid<T> instance();

    @Test
    default void identity() {
        final Arbitrary<T> arbitrary = newArbitrary();
        identity(arbitrary);
    }

    default void identity(final Arbitrary<T> arbitrary) {
        final Monoid<T> monoid = instance();

        final CheckResult checkResult = Property.def("monoid identity")
                .forAll(arbitrary)
                .suchThat(a -> {

                    Assertions.assertThat(monoid.combine(monoid.identity(), a)).isEqualTo(a);
                    Assertions.assertThat(monoid.combine(a, monoid.identity())).isEqualTo(a);

                    return true;
                })
                .check();

        PropertyTestUtils.assertSatisfied(checkResult);
    }
}
