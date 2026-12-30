typedef int Once;
Once a;

typedef int Twice;
Twice b;
Twice c;

typedef int Unused;

typedef int *PtrOnce;
PtrOnce p;

struct S { int m; };
typedef struct S StructOnce;
StructOnce s;

typedef int Chain1;
typedef Chain1 Chain2;
Chain2 ch;

typedef int A, B;
A ma;
B mb;
