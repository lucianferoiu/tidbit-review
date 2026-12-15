# Project

_Tidbit Review_ is a web application for sharing interesting ideas and tidbits with others, who can help each other learn interesting facts and concepts.
It features a listing of the most upvoted/hot tidbits shared by users, where a user can comment on, curate and upvote tidbits. It also provides a spaced repetition mechanism to help users remember their favorite tidbits.

# Rules for working together

- the development process is an iterative work on small features
- a new feature is the result of human prompting (me); it must be documented in its own file `./docs/features/F-NNN-short-name.md` (numbered sequentially), and listed with a one-line description in the `./docs/FEATURES.md` index; create a new git branch for it
- when starting the work on a new feature, read the @docs/ARCHITECTURE.md file to inform on the vision and the technical context
- each feature is first analysed for the best architectural and technical approach, interactively and iteratively (always ask me questions until you are at least 95% sure you understand what I asked); then the feature is broken down into small tasks (small enough to impact only a few files and typically span 10 to 100 lines of code); the tasks are documented/listed (as checklist) in the feature's file (`./docs/features/F-NNN-short-name.md`)
- when I am satisfied with the plan for the new feature, start implementing each task: tests are generated first, then the code to make the tests pass; when all tests succeed then commit and go ahead with the next task
- after all tasks of a feature are finished, initiate a code review and fix the findings that I approve of; then give me a chance to do an additional review using /revdiff
- sometimes I will write code myself (I will tell you when I do); if so, review the changes (diff uncommitted changes against `HEAD`, or committed feature changes against `main`) and challenge my solution iteratively until we're both happy
- feature branches are merged into `main` with a reference to the feature documentation file in the message and then deleted
- commit messages and feature documentation should be concise and focus on the _why_ rather than the _how_
