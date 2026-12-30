int a, b;
int main(void) {
  a = a + 1;
  b = a & b;
  if (a) b = !a;
  while (a - b) a = b ? a : -b;
  a <<= 1;
  return a, b;
}
