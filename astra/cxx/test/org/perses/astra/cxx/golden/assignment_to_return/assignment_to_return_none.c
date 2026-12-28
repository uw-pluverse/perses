int a, b, c[2];
int global = 1;
void returns_nothing() { a = b; }
int not_last() {
  a = b;
  b++;
}
int other_returned() {
  a = 1;
  return b;
}
int not_a_plain_assignment() { a += b; }
int nested() { b + (a = 1); }
int for_initializer() {
  for (a = 0; a < 2; a++) b++;
}
int declaration_only() { int d; }
int initializer_list() { int d[2] = {1, 2}; }
int two_variables() { int d = 1, e = 2; }
int main() { return 0; }
