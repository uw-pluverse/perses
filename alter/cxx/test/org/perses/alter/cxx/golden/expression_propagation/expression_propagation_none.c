int g(void);
int a, b;
int main() {
  int d = g() + 1;
  int e = a++;
  int f = (a = 2);
  int h = b;
  int k = 3;
  b = b + 2;
  return d + e + f + h + k + b;
}
int h(int, int);
volatile int v;
int increment() {
  int c = a + 1;
  return c * a++;
}
int nested_assignment() {
  int c = a + 1;
  return c * (a = 2);
}
int write_through_a_pointer(int *p) {
  int c = a + 1;
  return c * ++*p;
}
int other_call() {
  int c = a + 1;
  return c * h(1, 2);
}
int other_argument() {
  int c = a + 1;
  return h(c, a++);
}
int cast_variant_next_to_a_write() {
  unsigned c = a;
  return c * a++;
}
int volatile_value() {
  int c = v + 1;
  return c * v;
}
