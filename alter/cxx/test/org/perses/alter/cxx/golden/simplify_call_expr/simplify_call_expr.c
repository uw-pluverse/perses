struct S { int a; };
int scalar(int x, int *p) { return x; }
struct S mk(struct S in);
void run(void) {
  int a = 0;
  int *q = 0;
  struct S s = { 0 };
  scalar(a, q);
  s = mk(s);
}
