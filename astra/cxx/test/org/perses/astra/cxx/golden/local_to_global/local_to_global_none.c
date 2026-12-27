int g;
int f(int p) {
  static int s;
  return p + s + g;
}
int main() { return f(1); }
