int g;
int main(void) {
  short a, c;
  int unused;
  int i;
  c = g;
  a = c;
  if (g)
    a = 2;
  for (i = 0; i < 3; i++)
    g++;
  g = 0;
  return a + c;
}
