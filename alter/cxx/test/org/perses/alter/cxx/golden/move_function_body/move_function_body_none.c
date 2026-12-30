int adjacent(void);
int adjacent(void) { return 0; }

int standalone(void) { return 1; }

int g;
int main(void) { return adjacent() + standalone() + g; }
