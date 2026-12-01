# AI-Use Disclosure

**Project:** Stock Portfolio Suggestion Engine (CMPE 165, Fall 2026)
**Team:** Khyber Quraish, Mareli Valverde, Lily Maung

## AI tools used
- ChatGPT (OpenAI)

## What we used AI for
- Planning the project and breaking it into tasks
- Designing the architecture and the user interface
- Writing and explaining Java code
- Debugging and fixing errors
- Preparing test cases
- Organizing and editing the report

## What we did NOT use AI for
- The application does **not** call any AI API at runtime.
- Stock selection, allocations, and explanations come from fixed ranking rules in our own code.
- The historical prices come from Yahoo Finance, not from AI.

## How we checked AI output
- We ran and reviewed all code ourselves in IntelliJ IDEA.
- We wrote automated JUnit tests (39 passed) and ran manual checks (9 passed).
- We recomputed the returns and portfolio results independently from the CSV data.
- AI output can be wrong, so we did not use any code or calculation we had not tested.

## Responsibility
The team reviewed the final code, report, and slides and is responsible for the submission.

## Examples of AI help
-  "Asked ChatGPT to explain the Strategy design pattern; we then wrote our own RiskStrategy classes."
-  "Used AI to help find a bug in the CSV loader; we fixed and tested it ourselves."
