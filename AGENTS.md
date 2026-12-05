
# Minecraft Mod Development Rules

## Project Information
- Minecraft Version: 1.20.1
- Forge Version: 47.4.28
- Java Version: 17
- Gradle Version: 8.8
- Build System: Gradle

## General Rules
- Explain technical concepts in simple Arabic.
- Keep code, class names, and identifiers in English.
- Work step by step.
- Do not make large changes without explaining them first.
- Ask for approval before deleting or replacing important files.
- Do not change Minecraft, Forge, Java, or Gradle versions without approval.
- Preserve existing project functionality.
- Do not invent APIs or methods; verify Forge compatibility.

## Development Workflow
- Inspect existing code before modifying it.
- Make small, organized changes.
- Explain which files were changed and why.
- Use the Gradle wrapper to build the project.
- After code changes, run:

  `.\gradlew.bat build`

- Fix compilation errors before continuing.
- Never claim a build succeeded without checking its result.

## Collaboration
- Both Claude Code and Codex must follow this file.
- Avoid overwriting changes made by the other assistant.
- Check Git status before major changes.
- Keep project documentation updated.
