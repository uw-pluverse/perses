# Alter: AST-Level Transformations for Effective Reduction

Most reducers in Perses only delete from the parse tree of a program. Alter also *changes* the
program: it inlines a function, replaces a typedef with its underlying type, drops an unused
parameter, replaces a loop with its last iteration, and so on. Such changes reach results that
deletion alone cannot. For example, deletion cannot remove `copy` here, but Alter first prints
`base` instead, after which `copy` can be deleted:

```c
int base = 42;                      int base = 42;
int copy = base;          ->        int copy = base;
printf("%d\n", copy);               printf("%d\n", base);
```

Alter is language-specific: every supported language (C, C++ and Java) has its own transformations,
written against the AST of a mature parser for that language.

## Relation to Astra (ICSE 2027)

Alter is inspired by Astra, the tool in
[Agentic Program Reduction](https://cs.uwaterloo.ca/~cnsun/public/publication/icse27/), but it is a
different tool. Astra lets an LLM agent analyze a program and propose each edit. For Alter, an LLM
agent reduced programs by hand during development, and the edits that proved useful in general were
implemented as AST transformations, next to those ported from C-Reduce. Alter itself calls no LLM: it
applies a fixed list of transformations.

During its development, Alter was itself called Astra, so older commits use that name.

## How it works

1. A transformation parses the program into an AST and returns *variants*, each of which is the
   program with one change.
2. The variants are checked with the property test, and the smallest one that passes is kept. A
   transformation therefore need not preserve the behavior of the program, and a variant may even
   fail to compile: the property test rejects what does not work.
3. This repeats until the transformation finds nothing more. The reducer of a language runs its
   transformations in a fixed order, and repeats the whole list until none of them makes progress.
4. If the program changed, the main reducer runs again to delete what is no longer needed.

A variant may have as many tokens as the program it replaces, or more, since a change such as inlining
often pays off only after the deletion in step 4.

## Layout

| Directory | Content |
| --- | --- |
| `core/` | The language-agnostic contract of a transformation. |
| `reducer/` | The language-agnostic engine that runs an ordered list of transformations as a Perses reducer, and the base class of the reducer annotations. |
| `cxx/` | The C/C++ transformations, built on Eclipse CDT, and their reducers. |
| `java/` | The Java transformations, built on Eclipse JDT, their reducer, and the cross-file transformations that edit several files at once. |
| `registry/` | `AlterRegistry`, which maps each language to its reducers and cross-file transformations. |
| `test/` | The golden-test macros shared by the languages. |

## Running

Alter is part of the main `perses` binary and is on by default:

```
bazelisk run //src/org/perses:perses -- \
    --test-script r.sh --input-file t.c
```

| Flag | Default | Effect |
| --- | --- | --- |
| `--enable-alter` | `true` | Runs the reducer of the input's language right after the main reducer, and the cross-file transformations after the per-file reduction. No effect on a language without an Alter reducer. |
| `--enable-identifier-replacer` | `false` | For C and C++, also replaces uses of an identifier with another one of the same kind near the end of the pipeline. Off because of its cost. Requires `--enable-alter true`. |
| `--enable-finishing-stage` | `false` | For C and C++, runs transformations at the end of the pipeline that would hinder the other reducers earlier, such as moving a global variable into the function that uses it. The main loop then runs once more if the program changed. Requires `--enable-alter true`. |

Like the other reducers, the Alter reducers can also be the main reducer, with
`--alg alter_cxx_reducer` or `--alg alter_java_reducer`, whatever the value of `--enable-alter`.

## Adding a transformation

1. Add a subclass of `AbstractCdtTransformation` (C/C++) or `AbstractJdtTransformation` (Java) that
   returns the variants.
2. Add it to the list in `AlterCxxReducer` or `AlterJavaReducer`. The position matters, as each
   transformation sees the result of the ones before it.
3. Test it on a small inline program, and add two golden tests: one in which it produces variants, and
   one in which it must not produce any.

## Adding a language

1. Create `alter/<language>/` with the transformations, a reducer that lists them in order, and a
   reducer annotation that subclasses `AbstractAlterReducerAnnotation`; `java/` is the model to copy.
2. Map the language to its annotation, and to its cross-file transformations if it has any, in
   `AlterRegistry` in `registry/`.

## License of the C/C++ transformations

Many of the C/C++ transformations are ported from the `clang_delta` passes of
[C-Reduce](https://github.com/csmith-project/creduce); see `cxx/LICENSE-CREDUCE`.
