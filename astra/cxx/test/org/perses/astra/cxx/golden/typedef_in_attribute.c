typedef long T;
typedef T V __attribute__((__vector_size__(sizeof(T))));
typedef int U;
int u __attribute__((aligned(sizeof(U))));
typedef int aligned;
int w __attribute__((aligned(16), section("T aligned U")));
V v;
