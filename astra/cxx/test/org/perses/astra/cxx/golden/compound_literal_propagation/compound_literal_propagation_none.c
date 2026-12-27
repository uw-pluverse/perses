struct P { int x; } p = {1};
int arr[] = {1, 2};
int *q = {0};
int w = 5;
int g(void) {
  int z;
  z = 1;
  return p.x + arr[0] + *q + w + z;
}
