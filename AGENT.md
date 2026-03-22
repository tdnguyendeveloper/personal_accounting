# Agent Instructions

## File Modification Rules
- Before calling the `write_file` tool, always use `read_file` to check the current content.
- If the proposed new text is identical to the current file content, DO NOT attempt to write the file.
- In this case, simply report: "File [filename] is already up-to-date" and proceed to the next step of your plan.
- Never retry a write operation if the error indicates that the "new text is identical to the file's current content."

## String Management & Localization

*   **No Hardcoded Strings**: Never hardcode user-facing strings directly in layouts (.xml) or Compose code.
*   **Mandatory Migration**: If a task requires adding or changing text, always extract the string to `res/values/strings.xml`.
*   **Naming Convention**: Use lowercase with underscores for string names (e.g., `login_button_label`).
*   **Contextual Reuse**: Reuse existing strings in `strings.xml` if an exact match already exists to avoid duplicates.
*   **Exception**: For non-user-facing strings (like internal tags or keys), you may use constants in code if appropriate.

## Workflow Boundaries
- If an error occurs that you cannot resolve after one attempt, stop and ask the user for clarification instead of looping.
- Limit yourself to modifying a maximum of 3 files per turn to maintain stability.