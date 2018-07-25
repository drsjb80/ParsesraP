//
// Created by Francisco Duran on 6/12/18.
//
#include <unistd.h>
#include <wait.h>
#include <assert.h>
#include <errno.h>
#include <stdio.h>
#include <signal.h>

void handler(int signum)
{
    //if else statements for the signals passed
    if (signum == SIGILL) {
        assert(write(1, "SIGILL: Illegal Instruction\n", 28) >= 0);
    } else if (signum == SIGPIPE) {
        assert(write(1, "SIGPIPE: Broken pipe: write to pipe with no readers\n", 52) >= 0);
    } else if (signum == SIGTERM) {
        assert(write(1, "SIGTERM: Termination signal\n", 28) >= 0);
    } else if (signum == SIGFPE){
        assert(write(1, "SIGFPE: Floating-point exception\n", 33) >= 0);
    } else {
        assert(write(1, "Should definitely not be here\n", 30) >= 0);
    }
}

int main() {

    assert(printf("The following are signals:\n") > 0);

    struct sigaction action;
    action.sa_handler = handler;
    sigemptyset (&action.sa_mask);
    action.sa_flags = SA_RESTART;

    assert (sigaction (SIGILL, &action, NULL) == 0);
    assert (sigaction (SIGPIPE, &action, NULL) == 0);
    assert (sigaction (SIGTERM, &action, NULL) == 0);
    assert (sigaction (SIGFPE, &action, NULL) == 0);

    pid_t child;
    child = fork();

    if(child == 0)          // Child Process
    {
        errno = 0;

        int execlCheck = execl("/home/francisco/CLionProjects/OS_HW_2_Child/cmake-build-debug/OS_HW_2_Child",
                               "OS_HW_2_Child", "3", NULL);

        assert(execlCheck > 0);
        perror("execl error");

    }
    else if( child == -1)   // fork() error check
    {
        perror("fork() error");
    }
    else                    // Parent Process
    {
        int status;
        wait(&status);

        if (WIFEXITED(status))
        {
            assert(printf("Process childID: %d exited with status: %d\n", child, WEXITSTATUS(status)) > 0);
        }
    }
    return 0;
}