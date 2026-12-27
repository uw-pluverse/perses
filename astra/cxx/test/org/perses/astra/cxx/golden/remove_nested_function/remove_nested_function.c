int foo(void);
int bar(int);
int baz(int, int);
int qux(void);

void test(int x) {
  bar(foo());
  baz(foo(), bar(qux()));
  int y = bar(foo());
  if (bar(foo()))
    bar(foo());
  while (bar(foo()))
    baz(foo(), x);
  for (y = qux(); bar(foo()); y = qux())
    ;
}
