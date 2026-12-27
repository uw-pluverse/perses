long g();
long g(a, b, c, e)
long b;
char *c, *e;
{
  return a + b;
}
void h(c) {}
int main() {
  h(3);
  return g(1, 2, "x", "y");
}
