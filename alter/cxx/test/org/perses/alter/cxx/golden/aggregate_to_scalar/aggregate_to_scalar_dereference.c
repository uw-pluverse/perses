struct S { int x; int y; } s[2];
int a[2] = {1, 2}, m[2][2], *p;
int main() {
  *a = a[0] + a[1];
  m[1][0] = *m[1] + **m;
  *p = 1;
  s->y = s[0].y + (*s).y + s[1].y;
  return *(p + 1);
}
