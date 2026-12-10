package io.github.wildcat.fp.control;

import static io.github.wildcat.fp.utils.Types.genericCast;

import org.assertj.core.api.Assertions;
import org.jspecify.annotations.NonNull;

import io.github.wildcat.fp.hkt.Kind2;
import io.github.wildcat.fp.laws.typeclasses.core.Applicative2Laws;
import io.github.wildcat.fp.laws.typeclasses.core.Apply2Laws;
import io.github.wildcat.fp.laws.typeclasses.core.FlatMap2Laws;
import io.github.wildcat.fp.typeclasses.core.Applicative2;
import io.github.wildcat.fp.typeclasses.core.Apply2;
import io.github.wildcat.fp.typeclasses.core.FlatMap2;

public class EitherLawsTest implements Apply2Laws<Either.k> {
    @Override
    public Apply2<Either.k> instance() {
        return Either.apply2();
    }

    @Override
    public <A extends @NonNull Object, B extends @NonNull Object> Kind2<Either.k, A, B> unitA(final A a) {
        return Either.left(a);
    }

    @Override
    public <A extends @NonNull Object, B extends @NonNull Object> Kind2<Either.k, A, B> unitB(final B b) {
        return Either.right(b);
    }

    @Override
    public <A extends @NonNull Object, B extends @NonNull Object> void verifyEquals(
            final Kind2<Either.k, A, B> a,
            final Kind2<Either.k, A, B> b) {
        final Either<A, B> eitherA = genericCast(a.fix());
        final Either<A, B> eitherB = genericCast(b.fix());

        eitherA.whenLeft(la -> {
            eitherB.whenLeft(lb -> Assertions.assertThat(la).isEqualTo(lb))
                    .whenRight(ignored -> Assertions.fail("Expected Either.Left"));
        })
                .whenRight(ra -> {
                    eitherB.whenLeft(ignored -> Assertions.fail("Expected Either.Right"))
                            .whenRight(rb -> Assertions.assertThat(ra).isEqualTo(rb));
                });
    }

    static class Applicative2LawsTest extends EitherLawsTest implements Applicative2Laws<Either.k> {
        @Override
        public Applicative2<Either.k> instance() {
            return Either.applicative2();
        }
    }

    static class FlatMap2LawsTest extends EitherLawsTest implements FlatMap2Laws<Either.k> {
        @Override
        public FlatMap2<Either.k> instance() {
            return Either.flatMap2();
        }
    }
}
