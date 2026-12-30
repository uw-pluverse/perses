int rec(int a) { return rec(a); }
int undef(int a);
int sink;

void use(void) {
  sink = undef(sink);
}
