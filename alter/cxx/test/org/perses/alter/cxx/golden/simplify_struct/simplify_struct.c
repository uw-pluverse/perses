struct Inner { int x; };
struct Wrapper { struct Inner inner; };
struct Wrapper w;
struct Plain { int a; int b; };
struct Plain p;
int main() { return w.inner.x + p.a; }
