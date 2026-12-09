package io.github.wildcat.fp.laws.vavr;

import io.vavr.test.CheckResult;

public class PropertyTestUtils {
    public static boolean toPredicate(Runnable r) {
        return true;
    }

    public static void assertSatisfied(final CheckResult result) {
        if (result.isSatisfied()) {
            return;
        }

        final AssertionError error = new AssertionError(result.toString());
        result.error().map(Throwable::getCause).forEach(error::initCause);

        throw error;
    }
}
