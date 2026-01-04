# Intelligent Code Review System – Phase 1

Testing GitHub webhook PR event

## Overview
This module implements a static code analysis engine for Java source code using AST (Abstract Syntax Tree) parsing.

## Features
- Parses Java source code using JavaParser
- Detects code quality issues:
  - Long Methods
  - God Classes
  - Nested Loops (high time complexity)
- Configurable rule thresholds
- Extensible rule-based architecture

## Technologies Used
- Java
- Maven
- JavaParser (AST parsing)

## How It Works
1. Java source files are parsed into AST
2. AST nodes are traversed to analyze classes, methods, and loops
3. Code quality rules are applied
4. Issues are reported with severity and line numbers

## Sample Output

====== CODE REVIEW REPORT ======

Issue [Nested Loop Detected] Severity=HIGH | Class=SampleTest | Method=process | Line=5

================================
