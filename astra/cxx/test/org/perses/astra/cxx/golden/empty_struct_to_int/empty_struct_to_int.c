struct E { };
struct E global;
struct F { int used; };
struct G { int unusedf; };
int main() {
  struct E local;
  struct F f;
  return f.used;
}
