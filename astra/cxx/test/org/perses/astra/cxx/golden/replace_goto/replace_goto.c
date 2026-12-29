int a, b;
void f(void);
int shared_label() {
  if (a) goto out;
  f();
  if (b < 1) goto out;
  f();
  a = 1;
out:
  return a;
}
void returns_nothing() {
  if (a) { goto out; }
  int local = 1;
out:;
}
int backward() {
again:
  a--;
  if (a) goto again;
  return 0;
}
int leaves_loops() {
  while (a) {
    for (;;) {
      f();
      goto out;
    }
  }
  switch (b) {
    case 1:
      goto done;
  }
out:
  f();
done:
  return 1;
}
int needs_parentheses() {
  if (a && b) goto first;
  f();
first:
second:
  if (a || b) goto third;
  f();
  f();
third:
  if (a) goto second;
  return 0;
}
