unsigned c;
int main(int n) {
  c = n >> 1;
  n = 1 + n + c;
  n = n - 1 + c;
  n = n * 2 + 1;
  n = (n + 1);
  n += 1;
  return n == n + 1;
}
