int f(int);
int while_break(int n) {
  while (n) {
    if (f(n))
      break;
    n--;
  }
  return n;
}
int for_with_init(int n) {
  for (int i = 0; i < n; i++) {
    if (f(i))
      continue;
    if (f(n))
      break;
    n--;
  }
  return n;
}
int do_continue(int n) {
  do {
    if (f(n))
      continue;
    n--;
  } while (n);
  return n;
}
int nested(int n) {
  for (;;) {
    while (f(n))
      if (n)
        break;
    switch (n) {
    case 1:
      break;
    case 2:
      continue;
    }
    break;
  }
  return n;
}
int braceless(int n) {
  if (n)
    while (f(n))
      break;
  else
    goto end;
end:
  return n;
}
