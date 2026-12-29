int b, d[5];
int g(int);
int main(int n) {
  for (b = 0; b < n; b++) g(b);
  for (b = 0; b < 5; b += 2) g(b);
  for (b = 0; b < 5; n++) g(b);
  for (b = 0; b > 5; b++) g(b);
  for (b = 0; b; b++) g(b);
  for (d[0] = 0; d[0] < 5; d[0]++) g(n);
  for (;;) g(n);
  while (b < 5) b++;
  return 0;
}
