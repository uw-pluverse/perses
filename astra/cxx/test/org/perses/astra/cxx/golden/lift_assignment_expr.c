int f(int x);
int main() {
  int x = 0, y = 1, z = 2;
  if (x = y)
    return 1;
  for (z = 0; z < 3; z++)
    y = z;
  f(x += y);
  return 0;
}
