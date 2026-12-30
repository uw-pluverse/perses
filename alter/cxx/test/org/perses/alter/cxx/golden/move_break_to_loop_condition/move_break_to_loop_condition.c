int g(int);
int main(int n) {
  while (n) {
    if (g(n))
      break;
    n--;
  }
  while (n || g(1)) {
    if (n < 3) {
      break;
    }
    n--;
  }
  for (n = 5; n; n--) {
    if (n && g(n))
      break;
    g(2);
  }
  for (;; n++)
    if (!g(n))
      break;
  while (1) {
    n--;
    if (g(n))
      break;
  }
  for (;;) {
    if (n)
      break;
    g(3);
    if (n == 4)
      break;
  }
  return 0;
}
