int f(int);
int main(int n) {
  for (int i = 0; i < n; i++)
    f(i);
  while (n)
    switch (n) {
    case 1:
      break;
    default:
      n--;
    }
  do {
    if (n)
      return 1;
  } while (f(n));
  return 0;
}
