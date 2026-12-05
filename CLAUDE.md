# CLAUDE.md

The agent instructions for this project live in `.agents/`, so they stay independent of any specific AI tool.

## Project instructions
@.agents/instructions.md

## Skills
Skill definitions live in `.agents/skills/<skill-name>/SKILL.md`, for example `.agents/skills/list-shop-items/SKILL.md`.
Each one has a thin wrapper in `.claude/skills/<skill-name>/SKILL.md` that points to it.
Read a skill's file only when its task comes up or when asked to use it.
