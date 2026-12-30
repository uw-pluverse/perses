int g(int x);
int g(int x) {
  if (x)
    return x + 1;
  return 0;
}
char *str(void) { return 0; }
void already(void) { }
int main() {
  return g(2);
}
