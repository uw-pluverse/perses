struct S { int x; } s;
int a, b, c[2];
int g(int p) { return p; }
int end_of_body() { b = a + 1; }
int end_of_loop() {
  while (1) {
    if (a) return 0;
    b = c[1000];
  }
}
int without_braces() {
  if (a) b = 1;
  else s.x = 2;
  for (;;) c[1] = g(a);
}
int returned_after() {
  int d;
  d = g(a);
  return d;
}
int declared() { int d = g(a) * 2; }
int declared_and_returned() {
  int d = g(3);
  return (d);
}
int element_returned() {
  c[0] = a;
  return c[0];
}
int labeled() {
  if (a) goto L;
  a = 1;
L:
  b = a;
}
int chained() { a = b = 4; }
int *pointer() { int *p; p = &a; }
void *void_pointer() { void *p; p = &a; }
implicit_int() { a = 5; }
int main() { return 0; }
