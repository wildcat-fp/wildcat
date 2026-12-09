package io.github.wildcat.fp.laws.vavr;

import io.vavr.Tuple;
import io.vavr.test.Arbitrary;
import io.vavr.test.CheckResult;
import io.vavr.test.Gen;

public class PropertyTestUtils {
    public static void assertSatisfied(final CheckResult result) {
        if (result.isSatisfied()) {
            return;
        }

        final AssertionError error = new AssertionError(result.toString());
        result.error().map(Throwable::getCause).forEach(error::initCause);

        throw error;
    }

    public static Arbitrary<String> arbitraryStrings() {
        return Arbitrary.string(
        Gen.frequency(
            Tuple.of(1, Gen.choose('A', 'Z')),
            Tuple.of(1, Gen.choose('a', 'z')),
            Tuple.of(1, Gen.choose('0', '9'))));
    }
}
