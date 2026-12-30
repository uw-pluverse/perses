int f(int p) { return p; }
int g() { return 1; }
int main() {
  return f(g());
}
