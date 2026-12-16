---
name: java-code-review
description: Review Java source code for compilation, logic, exceptions, style, duplication, security, and performance issues
argument-hint: "[file or directory]"
allowed-tools:
  - read
  - grep
  - glob
  - exec
---

# Java Code Review

Review Java source code for the following categories of issues:

1. **Compilation errors** — code that does not compile, wrong types, missing imports. Use `./mvnw -q compile test-compile` to verify.
2. **Logical errors** — incorrect conditionals, off-by-one errors, wrong operators, unreachable code, incorrect return values, `==` vs `equals`, unhandled `null`/`Optional` cases.
3. **Exception handling** — catching `Exception`/`Throwable` too broadly, swallowed exceptions, missing error handling on risky operations, lost interrupt status on `InterruptedException`, resources not closed (use try-with-resources).
4. **Style compliance** — naming conventions, line length, import ordering (no wildcard imports), formatting, Javadoc on public APIs where useful.
5. **Code duplication** — repeated blocks that should be extracted into methods, copy-pasted logic across classes.
6. **Security vulnerabilities** — hardcoded secrets/credentials, SQL/command injection, unsafe deserialization, missing input validation (`@Valid`), weak crypto, insecure defaults, sensitive data in logs.
7. **Performance issues** — unnecessary loops, repeated computation, quadratic complexity, inefficient collections, excessive synchronization, blocking I/O on request threads without timeouts.

## Output format

For every issue found, provide:

- **Issue description** — what is wrong and why it matters
- **Severity** — Critical / High / Medium / Low
- **File and line number** — exact location (`path/to/File.java:line`)
- **Recommended correction** — how to fix it
- **Suggested code changes** — a concrete code snippet showing the fix

Group findings by severity, most severe first. If a category has no issues, say so briefly.

## Rules

- **Do not modify code unless explicitly requested.** Report findings and suggested changes only — never apply edits on your own initiative.
- Read the surrounding context before flagging an issue; do not report false positives.
- Prefer existing codebase conventions when suggesting fixes.
