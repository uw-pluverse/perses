struct Local { signed a : 18, b : 1; };
struct Global { int x; };
union InField { int i; char c; };
struct InCast { int x; };
struct InParameter { int x; };
struct __attribute__((packed)) WithAttribute { char c; int i; };
enum Color { RED, GREEN };
struct Outer { union InField field; } outer;
static const struct Global first, *second;
struct WithAttribute packed;
enum Color color = GREEN;
int f(struct InParameter *p) { return p->x; }
int main() {
  struct Inner { int y; };
  struct Local local = {1};
  struct Inner inner;
  return local.a + ((struct InCast *)&first)->x + sizeof(outer) + inner.y;
}
