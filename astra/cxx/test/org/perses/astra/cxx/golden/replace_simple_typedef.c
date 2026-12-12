typedef int ScalarUsed;
ScalarUsed a;
ScalarUsed b;

typedef int ScalarUnused;

typedef int *PtrScalar;
PtrScalar p;

enum E { X, Y };
typedef enum E EnumT;
EnumT e;

union U { int i; float f; };
typedef union U UnionT;
UnionT u;

struct S { int m; };
typedef struct S StructT;
StructT s;

typedef struct S2 { int m; } S2;

typedef struct S *PtrStruct;
PtrStruct ps;

typedef int FuncT(int);

typedef int ArrT[3];

typedef void VoidT;

typedef int M1, M2;
M1 m1;
M2 m2;
