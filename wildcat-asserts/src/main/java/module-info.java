
module io.github.wildcat.fp.asserts {
  // Wildcat dependencies
  requires transitive io.github.wildcat.fp.core;
  
  // Third-party dependencies
  requires transitive org.assertj.core;
  requires transitive org.checkerframework.checker.qual;
  
  // Public API
  exports io.github.wildcat.fp.asserts;
  exports io.github.wildcat.fp.asserts.control;
}
