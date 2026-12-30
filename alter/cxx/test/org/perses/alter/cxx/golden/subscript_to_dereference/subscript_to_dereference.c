struct S {
  int f;
  int g[2];
} s[2], *p[2];
int a[2], m[2][2];
int h(int *q, int i) {
  a[0] = q[0];
  s[0].f = s[1].g[0];
  p[1][0].f = 1;
  s[0].g[i] = i/a[0];
  m[i][0] += -a[0] * m[0][0];
  ++a[0];
  return *&a[0] + (q + 1)[0] + a[a[0]];
}
