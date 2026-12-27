package io.github.wildcat.fp.laws.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.junit.jupiter.api.Test;

import io.github.wildcat.fp.control.Validated;
import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind;
import io.github.wildcat.fp.laws.typeclasses.core.ApplicativeLaws;
import io.github.wildcat.fp.typeclasses.core.Applicative;

/** Exercises the shared functor, apply and applicative laws, plus both error branches. */
class ValidatedLawsTest implements ApplicativeLaws<Validated.k<String>> {
  @Override
  public Applicative<Validated.k<String>> instance() {
    return Validated.applicative((first, second) -> first + ", " + second);
  }

  @Override
  public <A extends @NonNull Object> Kind<Validated.k<String>, A> unit(A value) {
    return Validated.valid(value);
  }

  @Override
  public <A extends @NonNull Object> void verifyEquals(
      Kind<Validated.k<String>, A> a, Kind<Validated.k<String>, A> b) {
    assertThat(a).isEqualTo(b);
  }

  @Test
  void accumulatesIndependentFieldErrorsInOrder() {
    final Validated<String, String> name = Validated.invalid("name");
    final Validated<String, Integer> age = Validated.invalid("age");
    final Validated<String, NonNullFunction<? super Integer, ? extends String>> makeUser =
        name.map(n -> years -> n + years);

    assertThat(instance().ap(age, makeUser)).isEqualTo(Validated.invalid("name, age"));
    assertThat(instance().ap(Validated.valid(20), makeUser)).isEqualTo(name);
    assertThat(instance().ap(age, instance().pure(Object::toString))).isEqualTo(age);
  }

  @Test
  void mapsOnlyTheActiveBranch() {
    final Validated<String, Integer> bad = Validated.invalid("missing");
    final Validated<String, Integer> good = Validated.valid(42);
    assertThat(Validated.<String>functor().map(bad, Object::toString)).isEqualTo(bad);
    assertThat(Validated.<String>functor().map(good, Object::toString))
        .isEqualTo(Validated.valid("42"));
    assertThat(bad.bimap(String::length, Object::toString)).isEqualTo(Validated.invalid(7));
    assertThat(good.bimap(String::length, Object::toString)).isEqualTo(Validated.valid("42"));
  }

  @Test
  void bifunctorIdentityAndComposition() {
    final var bifunctor = Validated.bifunctor();
    for (Validated<String, Integer> result : List.of(
        Validated.<String, Integer>invalid("missing"), Validated.<String, Integer>valid(42))) {
      final var both = result.asKind2();
      assertThat(bifunctor.bimap(both, NonNullFunction.identity(), NonNullFunction.identity()))
          .isEqualTo(both);
      final var first = bifunctor.bimap(both, String::length, Object::toString);
      assertThat(bifunctor.bimap(first, Object::toString, String::length))
          .isEqualTo(bifunctor.bimap(both, s -> Integer.toString(s.length()),
              i -> i.toString().length()));
    }
  }
}
