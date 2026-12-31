int a;
void f(void) {
  if (a)
    return;
  a++;
  return;
}
int g(void) { return a; }
int main(void) {
  a = 1;
  f();
}
