int g(int);
int two_functions, read_first, used_after_loop, used_after_block;
int in_branch, after_label, only_read = 3, compound, address;
int *points_to = &address;
extern int elsewhere;
unsigned long long a, long_type;
struct { int x; } definition, source;
int array[2], reads_itself;
int writer() {
  two_functions = 1;
  return 0;
}
int reader() { return two_functions; }
int main(int n) {
  g(read_first);
  read_first = 1;
  for (used_after_loop = 0; used_after_loop < 5; used_after_loop++) g(1);
  g(used_after_loop);
  { used_after_block = 1; }
  g(used_after_block);
  if (n) in_branch = 1;
L:
  after_label = 1;
  g(only_read);
  compound += 1;
  address = 1;
  elsewhere = 1;
  long_type = 1;
  definition = source;
  array[0] = 1;
  reads_itself = reads_itself + 1;
  int local;
  local = 1;
  return local;
}
