int foo(void);
void bar(int);

int none(int a) {
  int b = foo();
  bar(b);
  return a;
}
