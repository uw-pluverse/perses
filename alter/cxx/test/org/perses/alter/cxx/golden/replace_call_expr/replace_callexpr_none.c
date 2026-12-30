int withlocal(int a) { int t = a; return t; }
void v(void) { return; }

int sink;
void use(void) {
  sink = withlocal(sink);
  v();
}
