//
// Created by omar on 6/5/18.
//

#include <unistd.h>
#include <assert.h>
#include <wait.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>

// Gotta mimic WinApi
void WndProc(int sig)
{
    // printf is UNSAFE to use in signal handlers, write is required as it is guaranteed to be thread safe
    switch(sig)
    {
        case SIGINT:
            write(1, "Keyboard Interrupt Received\n", 28);
            break;
        case SIGFPE:
            write(1, "Floating Point Exception Occurred\n", 34);
            break;
        case SIGSEGV:
            write(1, "Segmentation Fault\n", 19);
            break;
    }
}

int main()
{
    struct sigaction handler;
    handler.sa_handler = WndProc;
    sigemptyset(&handler.sa_mask);
    assert(sigaction(SIGINT, &handler, NULL) == 0);
    assert(sigaction(SIGINT, &handler, NULL) == 0);
    assert(sigaction(SIGINT, &handler, NULL) == 0); // three SIGINT calls give me a Interrupt by signal SIGFPE error?
    //assert(sigaction(SIGFPE, &handler, NULL) == 0);
    //assert(sigaction(SIGSEGV, &handler, NULL) == 0);

    pid_t childID;
    childID = fork();
    if(childID == 0) // child
    {
        pid_t parentID = getppid();
        assert(kill(parentID, SIGINT) >= 0);
        assert(kill(parentID, SIGFPE) >= 0);
        assert(kill(parentID, SIGSEGV) >= 0);
    }
    else if(childID == -1) // failed
    {
        perror("Fork failed to create a child process.");
        exit(1);
    }
    else // parent
    {
        int status;
        wait(&status);
    }
    return 1;
}