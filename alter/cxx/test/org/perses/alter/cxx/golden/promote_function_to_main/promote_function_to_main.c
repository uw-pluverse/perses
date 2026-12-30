typedef long V __attribute__((__vector_size__(8)));
int main(void);
static int helper(int x) { return x; }
int helper(int x);
V b() { return (V){b}; }
int (*fp(void))(int) { return helper; }
int caller(int y) { return helper(y) + (main != 0); }
int main(void) {
  return helper(1) + caller(2) + (fp() != 0);
}
