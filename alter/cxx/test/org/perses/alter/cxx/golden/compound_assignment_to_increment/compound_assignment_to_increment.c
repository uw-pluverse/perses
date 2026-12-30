int a, b[2];
int main(void) {
  a -= 1;
  b[a] += 2;
  for (; a < 10; a += 1)
    while (a > 1) a -= 1;
  return (a -= b[0]);
}
