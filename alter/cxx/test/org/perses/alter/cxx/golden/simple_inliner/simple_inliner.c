int sink;
int g;

int sq(int a) { return a * a; }
int two(int a, int b) { return a + b; }
int noparam(void) { return 7; }
void voidf(int a) { sink = a; return; }
int multiret(int a) { if (a) return a; return g; }
int self(int a) { return self(a); }
int undef(int a);

void use(void) {
  sink = sq(sink);
  sink = two(sink, g);
  sink = noparam();
  voidf(sink);
  sink = multiret(sink);
  sink = sq(sink + 1);
  sink = two(-5, ~100);
  sink = undef(sink);
  if (g)
    sink = sq(g);
}
