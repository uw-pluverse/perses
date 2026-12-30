int b, c, d[5];
int g(int);
int counts_up() {
  for (b = 0; b < 5; b++) d[b] = b;
  for (b = 0; b <= 5; ++b) g(b);
  for (b = 0; b != 5; b++) { g(b); g(c); }
  return 0;
}
int counts_down() {
  for (c = 4; c >= 0; c--) g(c);
  for (c = 4; c > 0; --c) g(c);
  for (c = 2; c != -7; c--) g(c);
  return 0;
}
int starts_elsewhere(int n) {
  for (; b < 5; b++) g(b);
  for (b; b < 5; b++) g(b);
  for (b = n; b < 5; b++) g(b);
  for (c = 1; b < 5; b++) g(b);
  return 0;
}
int one_iteration() {
  for (b = 3; b == 3; b++) g(b);
  return 0;
}
int constant_expression() {
  for (b = 0; b < 2 * 3; b++) g(b);
  return 0;
}
int needs_braces(int n) {
  if (n)
    for (b = 0; b < 5; b++) g(b);
  for (int i = 0; i < 5; i++) g(i);
  while (n)
    for (int i = 0, j = 0; i < 5; i++) g(i);
  return 0;
}
