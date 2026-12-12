struct S { int x; };
union U { int a; float b; };
struct S makeS();
union U makeU();
int main() {
  struct S s = makeS();
  union U u = makeU();
  return s.x + u.a;
}
