int f(int x, int y);
int f(int x, int y) { return x + y; }
int g(int z) { return z; }
int main() { return f(1, 2) + g(3); }
