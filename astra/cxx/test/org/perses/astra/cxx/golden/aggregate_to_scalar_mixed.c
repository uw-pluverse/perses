struct Inner { int a; int b; };
struct Outer { struct Inner inner; };
struct Outer o = {{100, 200}};
int f() {
  int arr[2] = {7, 8};
  struct Inner *p = 0;
  return arr[0] + o.inner.b + p->a;
}
