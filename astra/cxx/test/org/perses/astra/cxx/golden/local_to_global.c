int helper(int a) {
  int z;
  z = a;
  return z;
}
int main() {
  int x = 5;
  int *p, y = 2;
  return x + *p + y + helper(1);
}
