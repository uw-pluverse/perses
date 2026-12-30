int a, b, c;
int f(int x) { return x; }
int main(void) {
  a = b ? b : c;
  a = b > 0 ? f(b) : c + 1;
  a = b || c ? f(c) : 0;
  b = c ? a : (a = 1);
  b = c ? a = 1 : f(a);
  c = a ? b : c ? a : b;
  c = (a ? 1 : b) + 2;
  return a ?: b;
}
