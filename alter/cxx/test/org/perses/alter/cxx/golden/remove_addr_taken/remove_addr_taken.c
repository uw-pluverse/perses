void g();
enum E { X };
int main() {
  int i = 0;
  enum E e = X;
  int *p = &i;
  int **q = &p;
  if (&i == 0)
    return 1;
  if (&e == 0)
    return 2;
  g(&i);
  return 0;
}
