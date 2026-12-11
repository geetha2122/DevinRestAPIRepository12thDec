---
name: python-code-review
description: Review Python source code for syntax, logic, exceptions, PEP 8, duplication, security, and performance issues
argument-hint: "[file or directory]"
allowed-tools:
  - read
  - grep
  - glob
  - exec
---

# Python Code Review

Review Python source code for the following categories of issues:

1. **Syntax errors** — invalid syntax, incorrect indentation, malformed statements. Use `python -m py_compile` or `python -m ast` to verify files parse.
2. **Logical errors** — incorrect conditionals, off-by-one errors, wrong operators, unreachable code, incorrect return values, edge cases not handled.
3. **Exception handling** — bare `except:`, overly broad `except Exception`, swallowed exceptions, missing error handling on risky operations, exceptions raised in `finally`/`except` blocks.
4. **PEP 8 compliance** — naming conventions, line length, import ordering and grouping, whitespace, indentation, docstring conventions.
5. **Code duplication** — repeated blocks that should be extracted into functions, copy-pasted logic across files.
6. **Security vulnerabilities** — hardcoded secrets/credentials, SQL injection, command injection (`os.system`, `shell=True`), unsafe deserialization (`pickle`, `eval`, `exec`), missing input validation, weak crypto, insecure defaults.
7. **Performance issues** — unnecessary loops, repeated computation, quadratic complexity, inefficient data structures, unclosed resources, blocking I/O where async is expected.

## Output format

For every issue found, provide:

- **Issue description** — what is wrong and why it matters
- **Severity** — Critical / High / Medium / Low
- **File and line number** — exact location (`path/to/file.py:line`)
- **Recommended correction** — how to fix it
- **Suggested code changes** — a concrete code snippet showing the fix

Group findings by severity, most severe first. If a category has no issues, say so briefly.

## Rules

- **Do not modify code unless explicitly requested.** Report findings and suggested changes only — never apply edits on your own initiative.
- Read the surrounding context before flagging an issue; do not report false positives.
- Prefer existing codebase conventions when suggesting fixes.
