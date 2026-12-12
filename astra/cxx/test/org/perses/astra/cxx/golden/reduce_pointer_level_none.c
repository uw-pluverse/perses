struct S { int f; };

int sink;
struct S gs;

void use(void) {
  int x;
  x = gs.f;
  sink = x;
}
