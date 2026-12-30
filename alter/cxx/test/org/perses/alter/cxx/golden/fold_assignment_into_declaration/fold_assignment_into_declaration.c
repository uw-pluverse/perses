int g;
int main(void) {
  short a, c;
  int unused;
  c = g;
  a = c;
  if (g)
    a = 2;
  g = 0;
  return a + c;
}
