int a, b;
void f(void) {
  if (!a) return;
  a = 1;
  b = 2;
}
int g(void) {
  if (a) { b++; return 0; }
  a = 0;
  b--;
  return 1;
}
int h(void) {
  if (a < 3) {
    return b + 1;
  }
  int c = a;
  if (a && b) return b + 1;
  a = c;
  return 0;
}
int main(void) {
  while (a) {
    if (b) continue;
    a--;
  }
  for (; b; b--) {
    if (a) { a = 2; continue; }
    f();
  }
  return g() + h();
}
