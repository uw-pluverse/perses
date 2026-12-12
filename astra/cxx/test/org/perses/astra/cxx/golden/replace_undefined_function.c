int f(int);
int g(int);
int h(void);
int defined(int x) { return x; }
int main() { return f(1) + g(2) + h() + defined(3); }
