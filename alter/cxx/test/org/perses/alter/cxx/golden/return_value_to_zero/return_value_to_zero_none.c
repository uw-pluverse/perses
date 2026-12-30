struct S { int x; } s;
typedef struct S T;
union U { int i; } u;
T t;
int zero() { return 0; }
int literal() { return 5; }
double floating() { return 1.5; }
char *text() { return "text"; }
struct S struct_value() { return s; }
T typedef_value() { return t; }
union U union_value() { return u; }
struct S compound_literal() { return (struct S){1}; }
void no_value() { return; }
int no_return() { zero(); }
int main() { return 0; }
