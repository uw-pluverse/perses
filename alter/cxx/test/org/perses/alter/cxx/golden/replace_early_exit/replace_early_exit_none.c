int a, b;
void f(void) {
  if (a) return;
  a = 1;
  b = 2;
}
int g(void) {
  if (a) return 1;
  return 2;
}
int main(void) {
  while (a) {
    if (b) break;
    a--;
  }
  if (a) return 1; else b = 1;
  if (a && b) return 2;
  a = 2;
  f();
  while (b) {
    b--;
    if (a) continue;
  }
  return g();
}
