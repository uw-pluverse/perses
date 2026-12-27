int a, b;
int main(void) {
  if (a) b = 1; else b = 2;
  a = a || b;
  b = a && (b, 1);
  switch (a) { case 1: goto end; default: b = 0; }
end:
  return b;
}
