package io.github.wildcat.fp.instances.core.semigroup;

import io.github.wildcat.fp.laws.typeclasses.core.SemigroupLaws;
import io.github.wildcat.fp.typeclasses.core.Semigroup;
import io.vavr.Tuple;
import io.vavr.test.Arbitrary;
import io.vavr.test.Gen;

public class StringSemigroupLawsTest implements SemigroupLaws<String> {
  @Override
  public Semigroup<String> instance() {
    return Semigroups.forStrings();
  }

  @Override
  public Arbitrary<String> newArbitrary() {
    return Arbitrary.string(
        Gen.frequency(
            Tuple.of(1, Gen.choose('A', 'Z')),
            Tuple.of(1, Gen.choose('a', 'z')),
            Tuple.of(1, Gen.choose('0', '9'))));

  }
}
