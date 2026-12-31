int a;
void f(void) {
  a = 1;
  while (a) a--;
}
int main(void) {
  for (; a; a--) ;
  a = 1;
  for (a = 2; a; a--) ;
  a = 3;
  while (a) a--;
  a = 4;
label:
  for (; a; a--) ;
  if (a) a = 5;
  for (; a; a--) ;
  a = 6;
  a = 7;
  if (a) for (; a; a--) ;
  if (a) { a = 8; while (a) a--; a = 9; }
  if (a) { a = 8; do a--; while (a); }
  return 0;
}
