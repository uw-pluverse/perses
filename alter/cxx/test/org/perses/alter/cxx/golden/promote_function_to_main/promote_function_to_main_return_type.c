int main(void);
void run(void);
int shared(void), other;
void run(void) { other = shared(); }
static int hidden(void) { return 1; }
char *text(void) { return "a"; }
implicit() { return 2; }
int plain(void) { return 3; }
int shared(void) { return 4; }
int main(void) { run(); return hidden(); }
