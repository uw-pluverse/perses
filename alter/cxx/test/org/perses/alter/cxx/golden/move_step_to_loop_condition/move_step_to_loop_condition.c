int g(int);
int main(int n) {
  for (; n; n--)
    g(n);
  for (n = -3; n; ++n) {
    g(1);
  }
  if (n)
    for (int i = 5; i; --i)
      g(i);
  for (; n; n++)
    ;
  return 0;
}
