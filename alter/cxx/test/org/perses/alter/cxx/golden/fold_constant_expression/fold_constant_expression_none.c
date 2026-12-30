enum { E = 5 };
int a;
int not_shorter() {
  a = -5;
  a = (5);
  a = (-5);
  a = -1L;
  return 'a';
}
int not_only_literals(int l) {
  a = l + 1;
  a = E + 1;
  a = l + 1 + 2;
  a = '\n' + 1;
  a = 1.5 + 1;
  a = (float)1;
  a = (long)(char *)1;
  return sizeof(int);
}
