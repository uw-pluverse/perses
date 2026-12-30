int g(int);
int main(int n) {
  int a[2] = {1, 1};
  for (; n > 0; n--)
    g(n);
  for (; n; n -= 2)
    g(n);
  for (; n; a[0]--)
    g(n);
  for (; !n; n++)
    g(n);
  for (; n;)
    g(n);
  for (;; n++)
    g(n);
  for (; n; g(n))
    n--;
  return 0;
}
