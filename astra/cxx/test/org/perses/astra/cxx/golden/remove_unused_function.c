int decl_unused();
int def_unused() { return 1; }
int used() { return 2; }
int main() { return used(); }
