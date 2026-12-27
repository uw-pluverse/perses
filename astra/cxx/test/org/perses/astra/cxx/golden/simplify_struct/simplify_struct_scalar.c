typedef unsigned word;
struct Unused { int only; };
struct A { int a; } b;
struct Bits { signed low : 18; };
struct Alias { word value; };
struct Pointer { int *p; };
struct Array { int items[2]; };
struct Two { int x; int y; };
enum Color { RED };
struct Paint { enum Color color; };
int data[4];
int use(struct A *p) { return p->a + data[b.a]; }
int main() {
  struct A g = {1};
  struct Bits bits;
  struct Alias alias;
  struct Pointer pointer;
  struct Array array;
  struct Two two;
  struct Paint paint;
  bits.low = 3;
  alias.value = 4;
  paint.color = RED;
  b = g;
  g.a = data[b.a];
  return b.a ? b.a : *pointer.p + array.items[0] + two.x + use(&g);
}
