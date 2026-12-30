int a, b;
int main() {
  if (a) { if (b) a = 1; else a = 2; } else a = 3;
  if (a) { if (b) a = 1; b = 1; }
  if (a) { int c; if (b) a = 1; }
  if (a) while (b) if (a) b = 1;
  if (a || b) if (b = 1) a = 1;
  if (a) b = 1; else if (b) a = 1;
  return 0;
}
