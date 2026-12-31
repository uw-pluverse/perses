int helper(int a) {
  int z;
  z = a;
  return z;
}
void loop(int n) {
  for (int i = 0; i < n; i++) helper(i);
}
int main() {
  int x = 5;
  int *p, y = 2;
  return x + *p + y + helper(1);
}
