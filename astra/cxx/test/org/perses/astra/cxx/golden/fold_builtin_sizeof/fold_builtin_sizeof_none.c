typedef long T;
struct S { int x; };
int a = sizeof(struct S);
int b = sizeof(T);
int c = sizeof a;
char *s = "sizeof(int)";
int d __attribute__((section("sizeof(int)")));
