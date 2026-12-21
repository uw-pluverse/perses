int b;
int c;
int g(int);
int main(int n) {
  b = 0;
  for (; b < 10; b++)
    c--;
  for (b = 0; b != n; ++b) {
    c++;
  }
  for (c = 1, n = 2; b <= 3; b++)
    g(c);
  if (n)
    for (int i = 0; i < 4; i++)
      g(n);
  if (c)
    for (b = 0; b < 5; b++)
      g(c);
  return c;
}
