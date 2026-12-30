int g(int);
int alone;
int first, second, *pointer;
static int hidden;
int static swapped;
int with_value = 3;
unsigned long only_long;
struct S { int x; } s;
struct S copy, other_copy;
unsigned long long_with_value = 1, long_two;
int counter;
int in_block, twice;
volatile int never_cached;
int statement_before() {
  g(1);
  alone = 7;
  return g(alone);
}
int shared_declaration() {
  first = 1;
  second = 2;
  pointer = &first;
  return second + *pointer;
}
int storage_and_value() {
  hidden = 1;
  swapped = 2;
  with_value = 4;
  only_long = 5;
  never_cached = 6;
  return hidden + swapped + with_value + only_long + never_cached;
}
int longer_types() {
  copy = s;
  long_with_value = 2;
  return copy.x + long_with_value;
}
int loop() {
  for (counter = 0; counter < 5; counter++) g(counter);
  return 0;
}
int inner_block(int n) {
  if (n) {
    in_block = n;
    twice = g(in_block);
    twice = g(twice);
  }
  return 0;
}
