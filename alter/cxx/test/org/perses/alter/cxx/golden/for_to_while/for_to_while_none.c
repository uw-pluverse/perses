int g(int);
int main(int n) {
  for (n = 0;;)
    g(n);
  for (; n < 3; n++)
    g(n);
  for (int i = 0;;)
    g(i);
  while (n)
    n--;
  return 0;
}
