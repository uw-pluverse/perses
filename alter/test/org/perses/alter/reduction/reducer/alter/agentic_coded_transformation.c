typedef int base;
typedef base middle;
typedef middle top;
typedef int extra;
int main() {
  base a = 1;
  middle b = a;
  top c = b + 1;
  extra e = c;
  printf("%d", e);
  return 0;
}
