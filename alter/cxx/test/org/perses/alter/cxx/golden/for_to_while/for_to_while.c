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
  return 0;
}
