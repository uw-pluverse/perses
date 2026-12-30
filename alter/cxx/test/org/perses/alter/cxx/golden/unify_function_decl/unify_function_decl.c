static int f(int);
int f(int x) { return x; }
int g(void);
int g(void) { return 0; }
int main() { return f(1) + g(); }
