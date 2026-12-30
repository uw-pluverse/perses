struct UsedTwice { int x; };
struct UsedTwice a;
struct UsedTwice b;
struct Unused { int x; };
struct List { int x; struct List *next; };
struct WithVariable { int x; } c;
struct WithVariable *d;
struct { int x; } untagged;
struct Undefined *e;
typedef int Integer;
Integer g;
int main() { return a.x + b.x; }
