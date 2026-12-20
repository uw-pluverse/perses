typedef long V __attribute__((__vector_size__(sizeof(long))));
int a = sizeof(int);
int b = sizeof(unsigned long long int);
int c = sizeof(char *);
int d = sizeof(const short);
int e = sizeof(long double);
int f = sizeof(unsigned);
int g __attribute__((aligned(sizeof(double))));
