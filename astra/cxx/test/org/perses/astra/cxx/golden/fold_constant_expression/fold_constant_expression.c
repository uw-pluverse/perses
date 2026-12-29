typedef unsigned short u16;
int f(int);
int a, table[4];
int casts() {
  a = (unsigned short)-1;
  a = (u16)0x12345;
  a = (short)0XB001 - 1L - a;
  a = (char)200;
  a = (_Bool)7;
  a = (unsigned)-1;
  return(short)5;
}
int types_of_results() {
  a = 2147483647 + 1L;
  a = 1U - 2;
  a = 0xFFFFFFFF + 1;
  a = -1 < 1U;
  a = ~5U;
  a = ~5;
  a = -~0xD6L;
  a = 3000000000 / 2;
  a = 01777 | 0b11;
  return 7ull % 4;
}
int operators() {
  a = -7 / 2 * 3 - 1 % 4;
  a = 1 << 31 - 1 >> 2;
  a = 6 & 3 ^ 9 | 16;
  a = !5 || 2 >= 2 && 1 != 1;
  a = 'a' + 1;
  return 1 == 1;
}
int undefined() {
  a = 2147483647 + 2;
  a = 1 / 0;
  a = 1 % 0;
  a = 1 << 32;
  a = -1 >> 32;
  a = 1 << -1;
  a = -1 << 1;
  return 0;
}
int smallest_values() {
  a = -2147483647 - 1;
  a = 1 << 31;
  a = (-2147483647 - 1) / -1;
  return -9223372036854775807L - 1;
}
int surroundings(int l) {
  a = l-(1-3);
  a = l * (1 + 2) + (l + 1 + 2);
  a = f(2 + 3) + table[(1 + 1)];
  switch (l) case 1 + 1: return(1 + 2);
  return l ? 1 + 2 : -(2 + 2);
}
int array_size[2 * 3];
struct bits { int field : 1 + 2; };
