b() {}
int helper(int x) { return x; }
int (*fp(void))(int) { return helper; }
typedef long V __attribute__((__vector_size__(8)));
V d() {
  V a = {b};
  return a;
}
int caller(int y) {
  int (*p)(int) = helper;
  return helper(y) + helper(y + 1) + p(0) + caller(0);
}
int main() {
  return helper(1) + (fp() != 0);
}
