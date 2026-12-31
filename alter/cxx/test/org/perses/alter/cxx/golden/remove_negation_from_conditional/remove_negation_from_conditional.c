int a, b, c;
int f(int x) { return x; }
int main(void) {
  a = !b ? b : c;
  a = !(b && c) ? f(b) : c + 1;
  b = !!c ? 1 : 2;
  b = !c ? 1 : (a = 2);
  c = !a ? !b ? 1 : 2 : 3;
  c = !a ? 1 : b ? 2 : 3;
  return (!a ? b : a % b) + 1;
}
