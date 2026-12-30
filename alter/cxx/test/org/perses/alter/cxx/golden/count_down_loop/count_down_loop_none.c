int b;
int g(int);
int main(int n) {
  for (b = 0; b < 10; b++)
    g(b);
  for (b = 0; b < 10; b += 2)
    g(n);
  for (b = 0; b > 10; b++)
    g(n);
  for (b = 0; b < 10; n++)
    g(n);
  for (;;)
    g(n);
  return 0;
}
