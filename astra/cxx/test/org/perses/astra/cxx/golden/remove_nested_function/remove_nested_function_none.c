int foo(void);
int bar(int);

void test(int x) {
  foo();
  bar(x);
  int y = foo();
  if (foo())
    bar(x);
}
