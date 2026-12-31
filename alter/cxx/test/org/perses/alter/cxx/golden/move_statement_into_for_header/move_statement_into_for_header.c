int a, b;
void f(void) {
  a = 1;
  for (; a < 3; a++) b++;
}
int main(void) {
  int i = 0, j;
  for (; i < 3; i++) {
    a++;
    for (;;) break;
  }
  f();
  for (; b;) b--;
  return 0;
}
