int x, y = 1, *pointer;
struct S { int first, second; } s, t;
int one(int parameter) { return x + parameter; }
int two(int hides) {
  int y = 2;
  x = hides;
  x++;
  return x + y + one(x);
}
int old_style(m, n) short m; { return m; }
int fields() {
  s.first = 1;
  t = s;
  return s.first + *pointer;
}
int later() {
  int before = 1;
  { int inner = before; g(inner); }
  int after;
  return before;
}
int ordered(int m, int n) {
  if (m && n++) n = m;
  return n ? m++ : 0;
}
