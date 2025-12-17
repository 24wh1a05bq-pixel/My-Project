#include <stdio.h>
#include <string.h>

struct User {
    int id;
    char username[20];
    char password[20];
    int hasVoted;
};

struct Candidate {
    int id;
    char name[20];
    int votes;
};

struct User users[2] = {
    {1, "admin", "admin123", 0},
    {2, "user1", "user123", 0}
};

struct Candidate candidates[2] = {
    {1, "CandidateA", 0},
    {2, "CandidateB", 0}
};

int main() {
    char uname[20], pass[20];
    int choice;
    int found = -1;
    int i;

    printf("\n===== ONLINE VOTING SYSTEM =====\n");

    printf("Enter Username: ");
    scanf("%s", uname);

    printf("Enter Password: ");
    scanf("%s", pass);

    for (i = 0; i < 2; i++) {
        if (strcmp(users[i].username, uname) == 0 &&
            strcmp(users[i].password, pass) == 0) {
            found = i;
            break;
        }
    }

    if (found == -1) {
        printf("\nInvalid Login!\n");
        return 0;
    }

    printf("\nLogin Successful! Welcome %s\n", users[found].username);

    if (users[found].hasVoted == 1) {
        printf("\nYou have already voted. You cannot vote again.\n");
    } else {
        printf("\n--- Candidates ---\n");
        for (i = 0; i < 2; i++) {
            printf("%d. %s\n", candidates[i].id, candidates[i].name);
        }

        printf("\nEnter your vote (1 or 2): ");
        scanf("%d", &choice);

        if (choice < 1 || choice > 2) {
            printf("\nInvalid choice!\n");
            return 0;
        }

        candidates[choice - 1].votes++;
        users[found].hasVoted = 1;

        printf("\nVote Cast Successfully!\n");
    }

    printf("\n===== VOTING RESULTS =====\n");
    for (i = 0; i < 2; i++) {
        printf("%s : %d votes\n", candidates[i].name, candidates[i].votes);
    }

    printf("\nThank you for using Online Voting System!\n");

    return 0;
}
