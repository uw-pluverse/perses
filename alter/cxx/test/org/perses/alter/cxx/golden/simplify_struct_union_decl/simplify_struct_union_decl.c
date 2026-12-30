struct S { int x; };
struct S g;
struct S *p;
union U { int a; };
union U u;
int main() { return g.x + u.a; }
