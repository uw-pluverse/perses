int g(int);
int main(int n) {
  for (; n < 3; n++)
    g(n);
  for (n = 0; n < 3; n++)
    g(n);
  if (n)
    for (n = 0; g(n);)
      g(1);
  if (n)
    for (n = 0; g(n); n++)
      ;
  while (n)
    n--;
  return 0;
}
