int g(int);
int main(int n) {
  while (n) {
    g(1);
    if (g(n))
      break;
    n--;
  }
  while (n) {
    n--;
    if (g(n))
      break;
  }
  while (n) {
    if (g(n))
      break;
    else
      n--;
  }
  for (;; n++) {
    g(1);
    if (g(n))
      break;
  }
  do {
    if (g(n))
      break;
  } while (n);
  switch (n) {
  case 1:
    if (g(n))
      break;
  }
  return 0;
}
