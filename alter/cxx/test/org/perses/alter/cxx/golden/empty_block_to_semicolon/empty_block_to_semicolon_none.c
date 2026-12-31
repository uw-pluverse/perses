struct S {};
int a[2] = {};
void f(void) {}
int main(void) {
  while (a[0]) ;
  while (a[1]) { ; }
  if (a[0]) { f(); }
  return 0;
}
