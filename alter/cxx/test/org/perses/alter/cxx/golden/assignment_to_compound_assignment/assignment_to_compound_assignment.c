unsigned c;
int a[2];
struct S { int f; } s;
int main(int n) {
  c = c >> 1;
  c = c << n;
  n = n + 1;
  n = n - c * 2;
  a[0] = a[0] | 4;
  s.f = s.f ^ n;
  n = n % (c + 1);
  n = 1 + n;
  n = c * 2 + n;
  a[1] = n - a[1];
  return n;
}
