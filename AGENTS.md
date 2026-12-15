# Project

_Tidbit Review_ is a web application for sharing interesting ideas and tidbits with others, who can help each other learn interesting facts and concepts.
It features a listing of the most upvoted/hot tidbits shared by users, where a user can comment on, curate and upvote tidbits. It also provides a spaced repetition mechanism to help users remember their favorite tidbits.

# Rules for working together

- the development process is an iterative work on small features
- a new feature is the result of human prompting; it must be documented in its own file `./docs/features/F-NNN-short-name.md` (numbered sequentially), listed with a one-line description in the `./docs/FEATURES.md` index, and a new git branch for it will be created
- when starting the work on a new feature, read the @docs/ARCHITECTURE.md file to inform on the vision and the technical context
- each feature is first analysed for the best architectural and technical approach, interactively and iteratively - use planning mode for this; then the feature is broken down into small tasks (small enough to impact only a few files and span no more than 10 to 100 lines of code); the tasks are documented/listed (as checklist) in the feature's file (`./docs/features/F-NNN-short-name.md`)
- the code implementing each task is then generated (along tests) at the explicit prompting of a human; tests are generated first, then the code to make the tests pass; when all tests succeed the code is reviewed by a human, and is committed only after all review comments have been iteratively resolved
- after all tasks of a feature are finished, a code review is initiated; the code review focuses on security, simplicity and clarity of code and challenging the implemented solution
- feature branches are merged into `main` with a reference to the feature documentation file in the message and then deleted
- commit messages and feature documentation should be concise and focus on the _why_ rather than the _how_
- always ask me questions until you are at least 95% sure you understand what I asked
