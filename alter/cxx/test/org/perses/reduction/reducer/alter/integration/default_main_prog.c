int printf(const char *, ...);

int add(int a, int b) { return a + b; }

int main(void) {
  int junk = 99;
  int base = 42;
  int copy = base;
  int sum = add(1, 2);
  printf("%d\n", copy);
  return 0;
}
