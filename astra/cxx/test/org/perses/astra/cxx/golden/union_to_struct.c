union U { int a; int *b; };
union U global;
struct S { int x; };
int main() {
  union U local;
  return 0;
}
