typedef unsigned short u16;
struct S { int f; } s;
int table[4];
int differs(int a, double x) {
  unsigned minus = 1 - a;
  long widened = minus;
  short literal = 0xB001;
  const u16 aliased = s.f;
  unsigned long long flipped = ~a;
  float narrowed = x;
  char own_cast = (char)a;
  long both = ((unsigned)(a + 2));
  int index;
  index = x * 2;
  return widened + literal + aliased + flipped + narrowed + own_cast + both +
         index[table];
}
int skipped(int a, int *p) {
  int same = a;
  short twice = a;
  int *pointer = p + 1;
  long own_target = 0;
  own_target = (short)own_target;
  long effect = a++;
  return same + twice * twice + *pointer + own_target + effect * effect;
}
