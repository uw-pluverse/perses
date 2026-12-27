int f(int a, int b);
int main() {
  int x = 0, y = 0, z = 0;
  (x, y);
  z = (x, y, z);
  f(x, y);
  return 0;
}
