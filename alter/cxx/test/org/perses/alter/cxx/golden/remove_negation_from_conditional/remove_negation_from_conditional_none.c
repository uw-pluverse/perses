int a, b;
int main(void) {
  if (!a) b = 1; else b = 2;
  a = a ? !b : 1;
  a = -b ? 1 : 2;
  a = (!b && a) ? 1 : 2;
  b = !a ? b = 1 : 2;
  b = !a ? b, 1 : 2;
  return !a ?: b;
}
