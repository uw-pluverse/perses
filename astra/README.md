# Astra: Agentic Synthesis of Program Transformations for Effective Program Reduction

Astra adds reducers that *transform* a program on the AST of its language (inline a function,
replace a typedef with its underlying type, drop an unused parameter, ...) instead of deleting
from its parse tree. Such transformations reach results that deletion alone cannot, and every
variant they produce is checked by the property test, so a transformation may be unsound.

## Layout

| Directory | Content |
| --- | --- |
| `core/` | The language-agnostic contract of a transformation. |
| `reducer/` | The language-agnostic engine that runs an ordered list of transformations as a Perses reducer, and the base classes that plug a language into Perses. |
| `cxx/` | The C/C++ transformations, built on Eclipse CDT, and their reducer. |
| `java/` | The Java transformations, built on Eclipse JDT, their reducer, and the cross-file transformations that edit several files at once. |
| `test/` | The golden-test macros shared by the languages. |

## Running

Astra is off by default; `--enable-astra true` turns it on.

```
bazelisk run //astra/cxx/src:perses_cxx -- \
    --test-script r.sh --input-file t.c --enable-astra true
bazelisk run //astra/java/src:perses_java -- \
    --test-script r.sh --input-file T.java --enable-astra true
```

With the flag on, the astra reducer of the input's language runs right after the main reducer,
and is also selectable as the main reducer with `--alg astra_cxx_reducer` or
`--alg astra_java_reducer`.

## License of the C/C++ transformations

Many of the C/C++ transformations are ported from the `clang_delta` passes of
[C-Reduce](https://github.com/csmith-project/creduce); see `cxx/LICENSE-CREDUCE`.
