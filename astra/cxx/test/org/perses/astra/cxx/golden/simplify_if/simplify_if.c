int main() {
  int a = 0, b = 0;
  if (a)
    b = 1;
  if (b) {
    a = 2;
  } else {
    a = 3;
  }
  return a + b;
}
