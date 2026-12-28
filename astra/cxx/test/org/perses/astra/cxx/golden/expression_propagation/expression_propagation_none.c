int g(void);
int a, b;
int main() {
  int d = g() + 1;
  int e = a++;
  int f = (a = 2);
  int h = b;
  int k = 3;
  b = b + 2;
  return d * d + e * e + f * f + h + k + b;
}
