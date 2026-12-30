static int c = -5;
int a, b;
struct S { int f; } s;
int main() {
  int d = a | -(1 && b) - b;
  a = d;
  b = ~c + d * 2;
  b = -c;
  int e = a + b;
  s.f = e;
  return e;
}
