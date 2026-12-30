unsigned a;
int x;

void no_type(p) { a = p; }
long declared(p, q)
long p;
char *q;
{
  return p + *q;
}

int main() {
  no_type(x);
  return declared(x, "s");
}
