int a, b;
int without_braces() {
  if (a) if (b) a = 1;
  return 0;
}
int with_braces() {
  if (a > 1) {
    if (b < 2) {
      a = 1;
    }
  }
  return 0;
}
int one_else() {
  if (a) if (b) a = 1; else a = 2;
  if (a) { if (b) a = 1; } else a = 2;
  return 0;
}
int three_levels() {
  if (a) if (b) if (a + b) a = 1;
  return 0;
}
int parentheses() {
  if (a || b) if (b) a = 1;
  if (a) if (b = 1) a = 1;
  if (a || b) { if (a ? 1 : b) a = 1; }
  if (a && b) if (a | b) a = 1;
  return 0;
}
