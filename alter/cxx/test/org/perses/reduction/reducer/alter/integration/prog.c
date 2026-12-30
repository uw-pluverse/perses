typedef int myint;
typedef int ti1, ti2;
enum E { USED = 1, UNUSED };
struct S { int x; int gone; };
union U { int a; int b; };
struct Z { };
int grid[2][3];
struct S s = { 42 };
union U u = { 7 };
int sink;
ti1 t1g;
ti2 t2g;
static void kept(int pp);
void (*fp)(int) = kept;
int compute(void) { return 7; }
int helper(void) { return 3; }
int olds() { return 0; }
int main() {
  int dead;
  int local[2];
  int *ptr;
  int i;
  struct Z z;
  myint a = s.x;
  enum E e = USED;
  int *p = &sink;
  int **pq = &p;
  local[0] = a;
  local[1] = u.a;
  for (i = 0; i < 2; i++)
    sink = sink + local[i];
  sink = sink + grid[1][2];
  if (e == USED)
    sink = local[0];
  if (a = compute())
    sink = local[1];
  if (ptr == 0)
    sink = 9;
  while (sink) {
    if (a)
      break;
    sink = 5;
  }
  sink = (dead, a);
  sink = sink + e + (pq != 0) + (fp != 0) + olds(helper()) + t1g + t2g;
  return 0;
}
void kept(int pp) { pp; }
