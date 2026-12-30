int **p1;
int ***p2 = &p1;
int *q1;
int **q2;
int main() {
  q2 = &q1;
  return (p2 == &p1) && (q2 == &q1);
}
