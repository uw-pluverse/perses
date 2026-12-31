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
  if (a) {
    b = 5;
    while (b > a) b--;
  } else {
    int k = 2;
    while (k) {
      k--;
    }
  }
  return 0;
}
