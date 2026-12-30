struct S { int x; } s;
enum Color { RED, GREEN };
int a, b, c[2];
int g(int p) { return p; }
int calculation() { return a * (b + 1); }
int call() { return g(a); }
int several_returns() {
  if (a) return b;
  else return c[1];
  while (1) return s.x;
}
int side_effect() { return a = b++; }
int parentheses() { return (b); }
int negative() { return -1; }
enum Color enumerator() { return GREEN; }
int *pointer() { return &a; }
struct S *struct_pointer() { return &s; }
double floating() { return a / 2.0; }
int undeclared() { return missing(a); }
int main() { return a; }
