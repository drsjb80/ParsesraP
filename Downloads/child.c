//
// Created by Francisco Duran on 6/12/18.
//
#include <unistd.h>
#include <assert.h>
#include <errno.h>
#include <signal.h>
#include <stdlib.h>
#include <values.h>
#include <stdio.h>


int main(int argc, char *argv[]) {

    errno = 0;
    char *pEnd;
    long int value = strtol(argv[1], &pEnd, 0);

    if((errno != 0 && value == 0) || ((value == LONG_MAX || value == LONG_MIN) && errno == ERANGE))
    {
        perror("Strtol: Failed to convert to an int");
    }
    else if(pEnd == argv[1])
    {
        perror("Strtol: No digits were found in pEnd, pEnd == argv[1]");
    }
    else if(*pEnd != '\0')
    {
        assert(printf("Strtol: Further characters after number: %s", pEnd) > 0);
    }

    int sig1 = kill(getppid(), SIGILL);
    assert( sig1 >= 0);

    int sig2 = kill(getppid(), SIGPIPE);
    assert( sig2 >= 0);

    int sig3 = kill(getppid(), SIGTERM);
    assert(sig3 >= 0);

    // Same signal being sent three times
    for(int i = 0; i < value; i++)
    {
        int sig4 = kill(getppid(), SIGFPE);
        assert(sig4 >= 0);
    }

    exit(0);
}