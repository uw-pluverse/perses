int a[3];
int b[2];
int big[20];
int g[2][2];
int sink;
int main() {
  int i;
  for (i = 0; i < 3; i++) {
    sink = a[i] + b[i];
  }
  for (i = 2; i >= 0; i--) {
    sink = a[i];
  }
  for (i = 0; i < 2; i += 1) {
    sink = b[i] + big[i] + g[i][i];
  }
  return 0;
}
