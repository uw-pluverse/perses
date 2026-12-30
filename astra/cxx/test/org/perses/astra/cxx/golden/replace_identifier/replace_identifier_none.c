int number, *pointer;
struct S { int only; } s;
struct T { int only; } t;
int main() {
  number = s.only;
  *pointer = t.only;
  t = t;
  s = s;
  {
    int inner;
  }
  return number;
}
