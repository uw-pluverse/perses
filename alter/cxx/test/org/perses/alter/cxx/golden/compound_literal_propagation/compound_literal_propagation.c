typedef long V __attribute__((__vector_size__(8)));
struct S { int x; int y; };
V d() {
  V a = {d};
  return a;
}
int f(void) {
  static const struct S s = {1, 2};
  struct S t = {3, 4};
  int u = s.x + t.y;
  t = s;
  t.x++;
  return u + s.y;
}
