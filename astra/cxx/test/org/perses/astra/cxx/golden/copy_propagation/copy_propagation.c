struct S { int x; int y; };
union U { int m; int n; };
struct Pair { int a; int b; };

int vars(int a) {
  int b = a;
  int c;
  c = b;
  int d = 7;
  int e = a;
  c += a;
  return b + c + d;
}

int members(void) {
  struct S s = {1, 2};
  int arr[3] = {10, 20, 30};
  return s.x + s.y + arr[1] + arr[2];
}

int onions(void) {
  union U u = {5};
  return u.m + u.n;
}

int nested(void) {
  struct Pair pr[2] = {{1, 2}, {3, 4}};
  return pr[0].a + pr[1].b;
}
