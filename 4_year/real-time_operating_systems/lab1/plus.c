#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <fcntl.h>
#include <errno.h>

// command: ps -a | grep pterm > f.txt
int main(void)
{
    // open pipes
    int pipe_fd[2];
    if (pipe(pipe_fd) == -1)
    {
        perror("pipe");
        return 1;
    }

    pid_t pid1 = fork();
    if (pid1 < 0)
    {
        perror("fork");
        return 1;
    }

    if (pid1 == 0)
    {
        // first child: ps -a -> pipe
        if (dup2(pipe_fd[1], STDOUT_FILENO) == -1)
        {
            perror("dup2 ps");
            _exit(1);
        }
        close(pipe_fd[0]);
        close(pipe_fd[1]);
        execlp("ps", "ps", "-a", (char *)NULL);
        perror("execlp ps");
        _exit(1);
    }

    pid_t pid2 = fork();
    if (pid2 < 0)
    {
        perror("fork");
        return 1;
    }

    if (pid2 == 0)
    {
        // second child: pipe -> grep pterm > f.txt
        int fd = open("f.txt", O_WRONLY | O_CREAT | O_TRUNC, 0644);
        if (fd == -1)
        {
            perror("open f.txt");
            _exit(1);
        }
        if (dup2(pipe_fd[0], STDIN_FILENO) == -1)
        {
            perror("dup2 grep stdin");
            _exit(1);
        }
        if (dup2(fd, STDOUT_FILENO) == -1)
        {
            perror("dup2 f.txt");
            _exit(1);
        }
        close(fd);
        close(pipe_fd[0]);
        close(pipe_fd[1]);

        execlp("grep", "grep", "pterm", (char *)NULL);
        perror("execlp grep");
        _exit(1);
    }

    // parent: close pipes and wait for children
    close(pipe_fd[0]);
    close(pipe_fd[1]);

    int status;
    waitpid(pid1, &status, 0);
    waitpid(pid2, &status, 0);

    return 0;
}
