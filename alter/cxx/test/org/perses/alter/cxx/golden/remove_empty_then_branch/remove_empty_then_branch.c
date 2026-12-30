int a, b;
int variable() {
  if (a) ; else b = 1;
  return 0;
}
int already_negated() {
  if (!a) {} else { b = 1; }
  return 0;
}
int comparisons() {
  if (a == 1) ; else b = 1;
  if (a != 1) ; else b = 1;
  if (a < 1) ; else b = 1;
  if (a <= 1) ; else b = 1;
  if (a > 1) ; else b = 1;
  if (a >= b + 1) ; else b = 1;
  return 0;
}
int parentheses_do_not_fit() {
  if (a && b) ; else b = 1;
  return 0;
}
int parentheses_fit() {
  if (a && b) {} else b = 1;
  if (a = b) { ; { } } else b = 1;
  if (b, a) {} else b = 1;
  return 0;
}
int else_is_an_if() {
  if (a) ; else if (b) a = 1; else a = 2;
  return 0;
}
int empty_on_both_sides() {
  if (a) ; else ;
  return 0;
}
