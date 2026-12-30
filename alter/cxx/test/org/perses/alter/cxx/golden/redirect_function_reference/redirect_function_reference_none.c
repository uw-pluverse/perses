int value;
int helper(int x) { return x + value; }
int (*global_pointer)(int) = helper;
int recursive(int n) { return n ? recursive(n - 1) : 0; }
int main(void) {
  int helper_like = value;
  return helper_like;
}
