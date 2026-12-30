int g(int);
int main(int n) {
  for (;;)
    ;
  for (; n > 0;) {
    n--;
  }
  if (n)
    for (; g(n);)
      g(1);
  for (n = 0;;)
    g(n);
  for (n = 3; n;)
    n--;
  for (int i = 0; i < n;)
    i++;
again:
  for (n = 1; g(n);)
    g(2);
  return 0;
}
