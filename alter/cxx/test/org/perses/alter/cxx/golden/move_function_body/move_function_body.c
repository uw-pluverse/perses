int adjacent(void);
int adjacent(void) { return 0; }

int moved(void);
int filler(void) { return 1; }
int moved(void) { return 2; }

int (*fp)(void);
int standalone(void) { return 3; }

int g;
int late(void);
int separator;
int late(void) { return 5; }

int p(void), q(void);
int mid(void) { return 6; }
int p(void) { return 7; }
