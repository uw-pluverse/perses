int a;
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
  return 0;
}
