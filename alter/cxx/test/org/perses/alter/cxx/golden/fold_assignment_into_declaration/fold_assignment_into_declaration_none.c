typedef int t;
extern int e;
int f(void);
int g;
int main(void) {
  int x = 1;
  int y;
  int z;
  int w;
  int v;
  static int s;
  x = 2;
  y += 1;
  for (;;)
    z = 3;
  if (g)
    for (v = 0; v < 3; v++)
      ;
  {
    w = 4;
  }
  s = 5;
  g = 6;
  return x + y + z + w + s;
}
