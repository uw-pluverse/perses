struct S { int f; };
struct T { int *pf; };

int sink;
struct T t;

void take_pp(int **q);

void use(void) {
  int x;
  int **pp;
  struct S *sp;
  int *arr[3];

  *pp = &x;
  sink = **pp;
  take_pp(pp);
  sink = sp->f;
  sink = *arr[0];
  sink = *t.pf;
}
