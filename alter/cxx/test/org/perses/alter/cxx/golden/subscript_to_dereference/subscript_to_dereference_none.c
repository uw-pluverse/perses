struct S {
  int f;
} *p[2];
int a[2], m[2][2];
int (*g[1])(int);
int h(int i) {
  int b[1] = {0};
  a[1] = a[i];
  a[0]++;
  m[0][i] = p[0]->f;
  return g[0](i) + 0[a];
}
