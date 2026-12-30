int g(int);
int h(int, int);
int a, b;
int outermost_write() {
  int c = a + 1;
  a = c * 2;
  return 0;
}
int outermost_compound_write() {
  int c = a + 1;
  a += c;
  return 0;
}
int argument_of_nested_calls() {
  int c = a + 1;
  return g(1 + g(c));
}
int constant_next_to_a_write() {
  int c = -5;
  return c * a++;
}
int one_safe_read_of_three() {
  int c = a + 1;
  b = c * a++;
  b = c * g(1);
  return c;
}
int separate_statements() {
  int c = a + 1;
  a++;
  g(1);
  return c;
}
int cast_variant() {
  unsigned c = a - 1;
  return h(c, 2);
}
