int a;
void uncalled() {
  a = 1;
}
void called_between(int x) {
  a = x;
}
int recursive() {
  if (a) return recursive();
  a--;
}
int ends_in_return() {
  return a;
}
void empty() {}
int main() {
  int local = 2;
  called_between(local);
  if (local) empty();
  a++;
  return 0;
}
