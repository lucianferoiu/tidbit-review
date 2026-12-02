This document describes the high-level vision of the _Tidbit Review_ project, the high-level technical/systems architecture, data flow and feature-oriented core use cases.

# Conceptual Overview

## Core Concepts

The central concept of the project is the _tidbit_. It refers to a piece of text communicating an interesting idea, concept or postulate. The main purpose of the application is to facilitate sharing, refining and learning/remembering these tidbits.

To promote learning, it is important to engage both the social aspect (i.e. through a community that shares and debates ideas) and the psychological mechanisms of retention (using periodical reviews of, and challenges on the learned material).

To encourage community sharing, a user's reputation/standing is based on how often it engages with their own tidbits (e.g. review consistency), how it behaves in upvoting, commenting and refining the public tidbits, etc. This allows earning karma points, which unlocks greater access to making changes on the public data.
To encourage learning, the user is periodically challenged to review the material through a series of quizzes/games based on an spaced-repetition algorithm.

## Functional Use Cases

- users can create new tidbits, update/refine their metadata, and post/share them with other users
- users debate the shared tidbits via comments and replies to comments
- users can upvote and refine tidbits' details, contingent on them having good standing (karma points, engagement, etc.)
- the web application presents a ranking of the best-scored (hot) tidbits (similar to Hacker News), so that users can discover and debate interesting items
- the application facilitates the retention (remembering) of interesting tidbits by engaging the users to periodically _review_ their favorite ones
