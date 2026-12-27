package io.github.wildcat.fp.control;

import java.util.Objects;

import org.checkerframework.checker.nullness.qual.NonNull;

import io.github.wildcat.fp.fns.nonnull.NonNullFunction;
import io.github.wildcat.fp.hkt.Kind;
import io.github.wildcat.fp.hkt.Kind2;
import io.github.wildcat.fp.typeclasses.algebraic.Bifunctor;
import io.github.wildcat.fp.typeclasses.core.Applicative;
import io.github.wildcat.fp.typeclasses.core.Functor;
import io.github.wildcat.fp.typeclasses.core.Semigroup;
import io.github.wildcat.fp.typeclasses.oop.core.Mappable;

/**
 * The result of an independent check. Use {@link #applicative(Semigroup)} to
 * combine checks and keep every error in application order.
 *
 * <pre>{@code
 * Validated<String, String> name = Validated.invalid("Missing name");
 * Validated<String, Integer> age = Validated.invalid("Invalid age");
 * Validated<String, NonNullFunction<Integer, String>> format =
 *     name.map(n -> years -> n + " (" + years + ")");
 * // Invalid("Missing name, Invalid age")
 * age.ap(format, (first, second) -> first + ", " + second);
 * }</pre>
 *
 * @param <E> the error type, for example a list of validation messages
 * @param <A> the successful value type
 */
public sealed interface Validated<E extends @NonNull Object, A extends @NonNull Object>
    extends Kind<Validated.k<E>, A>, Mappable<A> permits Validated.Valid, Validated.Invalid {

  /** A successful validation. */
  record Valid<E extends @NonNull Object, A extends @NonNull Object>(A value)
      implements Validated<E, A> {
    public Valid {
      Objects.requireNonNull(value);
    }

    @Override
    public <B extends @NonNull Object> B fold(
        NonNullFunction<? super E, ? extends B> onInvalid,
        NonNullFunction<? super A, ? extends B> onValid) {
      return onValid.apply(value);
    }
  }

  /** A failed validation, possibly carrying several combined errors. */
  record Invalid<E extends @NonNull Object, A extends @NonNull Object>(E error)
      implements Validated<E, A> {
    public Invalid {
      Objects.requireNonNull(error);
    }

    @Override
    public <B extends @NonNull Object> B fold(
        NonNullFunction<? super E, ? extends B> onInvalid,
        NonNullFunction<? super A, ? extends B> onValid) {
      return onInvalid.apply(error);
    }
  }

  /** Wrap a successful value. */
  static <E extends @NonNull Object, A extends @NonNull Object> Validated<E, A> valid(A value) {
    return new Valid<>(value);
  }

  /** Wrap a validation error. */
  static <E extends @NonNull Object, A extends @NonNull Object> Validated<E, A> invalid(E error) {
    return new Invalid<>(error);
  }

  /** Eliminate the two cases by applying only the matching function. */
  <B extends @NonNull Object> B fold(
      NonNullFunction<? super E, ? extends B> onInvalid,
      NonNullFunction<? super A, ? extends B> onValid);

  /** Transform only successful results. */
  @Override
  default <B extends @NonNull Object> Validated<E, B> map(NonNullFunction<? super A, ? extends B> f) {
    return bimap(NonNullFunction.identity(), f);
  }

  /** Transform the error or the successful value, preserving the branch. */
  default <F extends @NonNull Object, B extends @NonNull Object> Validated<F, B> bimap(
      NonNullFunction<? super E, ? extends F> onInvalid,
      NonNullFunction<? super A, ? extends B> onValid) {
    return fold(error -> invalid(onInvalid.apply(error)), value -> valid(onValid.apply(value)));
  }

  /** Apply a validated function. Errors in the function precede errors in its argument. */
  default <B extends @NonNull Object> Validated<E, B> ap(
      Validated<E, ? extends NonNullFunction<? super A, ? extends B>> function,
      Semigroup<E> errors) {
    return function.fold(
        first -> fold(second -> invalid(errors.combine(first, second)), ignored -> invalid(first)),
        this::map);
  }

  /** Unary witness with the error type fixed. */
  interface k<E extends @NonNull Object> extends Applicative.k {}

  /** Binary witness for mapping over both type parameters. */
  interface k2 extends Bifunctor.k {}

  /**
   * The binary view is separate because Kind and Kind2 have incompatible fix() methods.
   */
  record Both<E extends @NonNull Object, A extends @NonNull Object>(Validated<E, A> value)
      implements Kind2<k2, E, A> {
    public Both {
      Objects.requireNonNull(value);
    }
  }

  /** View this result as a binary type constructor for {@link #bifunctor()}. */
  default Both<E, A> asKind2() {
    return new Both<>(this);
  }

  /** Map successful values without requiring a way to combine errors. */
  static <E extends @NonNull Object> Functor<k<E>> functor() {
    return new ValidatedFunctor<>();
  }

  /** Combine independent results using an associative operation on errors. */
  static <E extends @NonNull Object> Applicative<k<E>> applicative(Semigroup<E> errors) {
    return new ValidatedApplicative<>(errors);
  }

  /** Map over both branches of the binary view. */
  static Bifunctor<k2> bifunctor() {
    return new Bifunctor<>() {
      @Override
      public <L extends @NonNull Object, R extends @NonNull Object,
          F extends @NonNull Object, B extends @NonNull Object> Both<F, B> bimap(
          Kind2<k2, L, R> fa,
          NonNullFunction<? super L, ? extends F> f,
          NonNullFunction<? super R, ? extends B> g) {
        final Both<L, R> both = fa.fix();
        return both.value().<F, B>bimap(f, g).asKind2();
      }
    };
  }
}

class ValidatedFunctor<E extends @NonNull Object> implements Functor<Validated.k<E>> {
  @Override
  public <A extends @NonNull Object, B extends @NonNull Object> Validated<E, B> map(
      Kind<Validated.k<E>, A> fa, NonNullFunction<? super A, ? extends B> f) {
    final Validated<E, A> value = fa.fix();
    return value.map(f);
  }
}

final class ValidatedApplicative<E extends @NonNull Object> extends ValidatedFunctor<E>
    implements Applicative<Validated.k<E>> {
  private final Semigroup<E> errors;

  ValidatedApplicative(Semigroup<E> errors) {
    this.errors = Objects.requireNonNull(errors);
  }

  @Override
  public <A extends @NonNull Object> Validated<E, A> pure(A value) {
    return Validated.valid(value);
  }

  @Override
  public <A extends @NonNull Object, B extends @NonNull Object> Validated<E, B> ap(
      Kind<Validated.k<E>, A> fa,
      Kind<Validated.k<E>, NonNullFunction<? super A, ? extends B>> f) {
    final Validated<E, A> value = fa.fix();
    final Validated<E, NonNullFunction<? super A, ? extends B>> function = f.fix();
    return value.ap(function, errors);
  }
}
