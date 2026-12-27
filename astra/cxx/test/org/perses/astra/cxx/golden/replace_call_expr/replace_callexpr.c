int g;
struct S { int m; };
struct S gs;
int arr[3];

int add(int a, int b) { return a + b; }
int konst(void) { return 5; }
int glob(void) { return g; }
int multi(int a) { return a; return g; }
int cond(int a, int b) { return a ? b : g; }
int un(int a) { return -a; }
int cst(int a) { return (long)a; }
int fld(void) { return gs.m; }
int idx(int a) { return arr[a]; }
int pick(int a, int b) { return b; }

int sink;
void use(void) {
  sink = add(sink, 1);
  sink = konst();
  sink = glob();
  sink = multi(sink);
  sink = cond(sink, 1);
  sink = un(sink);
  sink = cst(sink);
  sink = fld();
  sink = idx(sink);
  sink = pick(sink);
}
