#include<stdio.h>
#include<signal.h>
#include<unistd.h>
#include<stdlib.h>
#include<assert.h>
#include<sys/wait>

void handler(int signum)
{
	if(signum == SIGSEGV)
	{
		printf("Signal SIGSEGV Processed\n");
	}
	if(signum == SIGPOLL)
	{
		printf("Signal SIGPOLL Processed\n");
	}
	if(signum == SIGINT)
	{
		printf("Signal SIGINT Processed\n");
	}
}

int main(void) 
{
	pid_t pid, ppid;
	pid = fork();
	ppid = getpid();

	struct sigaction action;
	action.sa_handler = handler;
	sigemptyset (&action.sa_mask);
	action.sa_flags = SA_RESTART;
	assert (sigaction (SIGUSR1, &action, NULL) == 0);

	signal(SIGSEGV, handler); 
	signal(SIGPOLL, handler);
	signal(SIGINT, handler);

	if(pid == 0)
	{
		kill(ppid, SIGSEGV);

		kill(ppid, SIGPOLL);

		kill(ppid, SIGINT);
		kill(ppid, SIGINT);
		kill(ppid, SIGINT);

		exit(0);
	}	

	return 0;
}