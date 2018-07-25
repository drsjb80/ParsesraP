/*
Websites referred
http://www.gnu.org/software/libc/manual/html_node/index.html#toc-Signal-Handling-1
https://linux.die.net/man/2/sigaction

I don't believe I have the fork and execl running properly as the program
hangs at execl. Because of this I am unsure if any of the code is functioning properly.
I plan to come by your office before class on monday.
*/
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <signal.h>
#include <errno.h>
#include <stdlib.h>
#include <stdio.h>
#include <assert.h>

void handler_1 (int signum) {
	assert(signum == SIGUSR1);
	printf("\nFirst signal recieved");
	}
void handler_2 (int signum) {
	assert(signum == SIGUSR2);
	printf("\nSecond signal recieved");
	}
void handler_3 (int signum) {
	assert(signum == SIGTRAP);
	printf("\nThird signal recieved");
	exit(0);
	}

int main( int argc, char *argv[]){
  int                          error_number, status,ppid;
  pid_t                        parent_id, child_id;
  struct sigaction     	       action_1, action_2, action_3;
  
  parent_id = getpid();
  ppid = parent_id;

//Sigaction structure for the first handler   
  struct sigaction *s_action = &action_1; 
  s_action->sa_handler = handler_1;
  error_number = sigemptyset (&action_1.sa_mask);
  if (error_number < 0){
    printf ("\nError in call: sigemptyset");
    perror("sigemptyset");
    exit (EXIT_FAILURE);
    }
  s_action->sa_flags = SA_RESTART;
  
//Sigaction structure for the second handler  
  *s_action = action_2; 
  s_action->sa_handler = handler_2;
  error_number = sigemptyset (&action_2.sa_mask);
  if (error_number < 0){
    printf ("\nError in call: sigemptyset");
    perror("sigemptyset");
    exit (EXIT_FAILURE);
    }
  s_action->sa_flags = SA_RESTART;
  
//Sigaction structure for the third handler
  *s_action = action_3; 
  s_action->sa_handler = handler_3;
  error_number = sigemptyset (&action_3.sa_mask);
  if (error_number < 0){
    printf ("\nError in call: sigemptyset");
    perror("sigemptyset");
    exit (EXIT_FAILURE);
    }
  s_action->sa_flags = SA_RESTART;  
  
//Fork a child process
  child_id = fork();
  if (child_id < 0){
      perror("fork");
      printf("\nChild is stillborn");
      exit(EXIT_FAILURE);
  }
  
  else if(child_id == 0){
	child_id = getpid();
	printf("\nChild PID: %d\n", child_id);
	printf("\nParent PID: %d\n", parent_id);
	printf("\nCall successful... ");
	execl("./child","child",ppid , NULL);
	}
	
  else{
	parent_id = waitpid(child_id, &status, WNOHANG);
	if(parent_id < 0){
		printf("\nWait failed");
		perror("waitpid");
		exit(EXIT_FAILURE);
		}
	}
  
  return 0;
}
