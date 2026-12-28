int g(int);
int a, b;
int in_a_list() {
  int c = g(b), d = g(0), e = g(d);
  b = e - c;
  return 0;
}
int assigned_later() {
  int c;
  c = g(a) + 1;
  return c * 2;
}
int other_effects() {
  int c = a++, d;
  d = (b = 2);
  return -c + d;
}
int read_in_a_loop() {
  int c = g(1);
  while (a) b += c;
  return 0;
}
int written_again() {
  int c = g(1);
  b = c;
  c = g(2);
  c = c + 1;
  return c * c;
}
int reads_itself(int p) {
  p = g(p);
  return p;
}
int not_in_a_block() {
  int d;
  for (int i = g(5); i;) ;
  if (a) d = g(6);
  return d;
}
int skipped() {
  int read_twice = g(1);
  int addressed = g(2);
  int incremented = g(3);
  int unused = g(4);
  int overwritten = g(5);
  incremented++;
  overwritten = 3;
  return read_twice + read_twice + *&addressed + overwritten;
}
