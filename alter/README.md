# Alter: Agentic Synthesis of Program Transformations for Effective Program Reduction

Alter adds reducers that *transform* a program on the AST of its language (inline a function,
replace a typedef with its underlying type, drop an unused parameter, ...) instead of deleting
from its parse tree. Such transformations reach results that deletion alone cannot, and every
variant they produce is checked by the property test, so a transformation may be unsound.

## Layout

| Directory | Content |
| --- | --- |
| `core/` | The language-agnostic contract of a transformation. |
| `reducer/` | The language-agnostic engine that runs an ordered list of transformations as a Perses reducer, and the base class of the reducer annotations. |
| `cxx/` | The C/C++ transformations, built on Eclipse CDT, and their reducer. |
| `java/` | The Java transformations, built on Eclipse JDT, their reducer, and the cross-file transformations that edit several files at once. |
| `registry/` | `AlterRegistry`, which maps each language to its alter reducer and cross-file transformations. |
| `test/` | The golden-test macros shared by the languages. |

## Running

Alter runs in the main `perses` binary. By default, the alter reducer of the input's language
runs in the pipeline right after the main reducer, and the cross-file transformations of the inputs'
languages run after the per-file reduction. `--enable-alter false` turns both off.

`--enable-identifier-replacer true` adds a reducer for C and C++ near the end of the pipeline, which
replaces uses of an identifier with another one of the same kind. It is off by default because of
its cost.

```
bazelisk run //src/org/perses:perses -- \
    --test-script r.sh --input-file t.c
```

The flag has no effect on an input whose language has no alter reducer. Like the other reducers,
the alter reducers can also be the main reducer, with `--alg alter_cxx_reducer` or
`--alg alter_java_reducer`, with or without the flag.

## Adding a language

1. Create `alter/<language>/` with the transformations, a reducer that lists them in order, and a
   reducer annotation that subclasses `AbstractAlterReducerAnnotation`; `java/` is the model to copy.
2. Map the language to its annotation, and to its cross-file transformations if it has any, in
   `AlterRegistry` in `registry/`.

## License of the C/C++ transformations

Many of the C/C++ transformations are ported from the `clang_delta` passes of
[C-Reduce](https://github.com/csmith-project/creduce); see `cxx/LICENSE-CREDUCE`.
