# Intelligent Code Review System – Analysis Engine

## Overview
A static code-analysis engine for Java source code built on AST (Abstract Syntax
Tree) parsing. It parses Java files, applies a set of pluggable rules, and
reports code-quality and security issues with severity and line numbers.

This module is the analysis core of a larger planned platform. It is designed to
be embedded (as a library) by higher-level services later on.

## Features
- Parses Java source using JavaParser
- Pluggable, rule-based architecture (`CodeRule` strategy interface)
- Externalised, overridable thresholds (`rules.properties`)
- Detects:
  | Rule | Type | Default Severity |
  |------|------|------------------|
  | Long Method | `LONG_METHOD` | MEDIUM |
  | God Class | `GOD_CLASS` | HIGH |
  | Nested Loop | `NESTED_LOOP` | HIGH |
  | Empty Catch Block | `EMPTY_CATCH` | MEDIUM |
  | Magic Number | `MAGIC_NUMBER` | LOW |
  | Hardcoded Secret | `HARDCODED_SECRET` | HIGH |

## Technologies
- Java 17+ (built/tested on 21)
- Maven
- Spring Boot 3.3 (web, validation, actuator)
- springdoc-openapi (Swagger UI / OpenAPI docs)
- JavaParser (AST parsing)
- Jackson (JSON report serialization)
- JUnit 5 + Mockito + JaCoCo (tests & coverage)

The module has two entry points sharing the same engine: a **CLI** (`Main`)
and a **REST service** (`CodeReviewApplication`).

## Architecture

```
File
 └─> JavaASTParser        parse into a CompilationUnit
      └─> RuleEngine       apply every registered CodeRule
           ├─ LongMethodRule
           ├─ GodClassRule
           ├─ NestedLoopRule
           ├─ EmptyCatchBlockRule
           ├─ MagicNumberRule
           └─ HardcodedSecretRule
      └─> List<Issue>       aggregated findings
           └─> AnalysisReport      file + issues + summary counts
                └─> ReportFormatter    text (console) or JSON
```

**Core engine** (`com.codereview.engine`)
- `model/` – `Issue`, `Severity`, `IssueType`, `AnalysisReport` (typed domain model)
- `rules/` – one class per rule, all implementing `CodeRule`
- `analyzer/RuleEngine` – registers and runs rules
- `report/` – `ReportFormatter` strategy: `ConsoleReportFormatter`, `JsonReportFormatter`
- `parser/JavaASTParser` – file/string → AST (`parse(String)` is thread-safe)
- `util/AstUtils` – shared AST helpers (line counts, enclosing class/method)
- `util/RuleConfig` – thresholds, loaded from `rules.properties` with defaults

**Web layer** (`com.codereview.api`) — thin adapter over the engine
- `AnalysisController` – `POST /api/v1/analyze`
- `service/AnalysisService` – parse + evaluate + build report
- `config/EngineConfig` – engine beans (`RuleEngine`, `JavaASTParser`, `RuleConfig`)
- `dto/` – `AnalyzeRequest`, `ErrorResponse`
- `ApiExceptionHandler` – maps parse/validation errors to `400`

## Configuration
Thresholds are read from `src/main/resources/rules.properties`; any omitted key
falls back to a built-in default:

```properties
maxMethodLines=40
maxMethodsPerClass=20
magicNumberMaxAbs=2
```

## Build & Run

```bash
# Build and run the test suite (with coverage report at target/site/jacoco)
mvn clean test

# Analyse the bundled sample file (text output)
mvn exec:java

# Analyse any Java file
mvn exec:java -Dexec.args="/path/to/YourFile.java"

# Emit machine-readable JSON (for services / PR bots / dashboards)
mvn exec:java -Dexec.args="/path/to/YourFile.java --format=json"
```

`Main` accepts an optional file path and an optional `--format=text|json`
(default `text`).

## Output Formats

Rendering is decoupled from analysis via the `ReportFormatter` strategy, so new
formats can be added without touching the engine.

### Text (default)

```
====== CODE REVIEW REPORT ======

Issue [Nested Loop Detected] Severity=HIGH | Class=SampleTest | Method=process | Line=5
Issue [Magic Number] Severity=LOW | Class=SampleTest | Method=process | Line=6
Issue [Magic Number] Severity=LOW | Class=SampleTest | Method=process | Line=7

Summary: 3 issue(s) [LOW=2, HIGH=1]
================================
```

### JSON (`--format=json`)

```json
{
  "fileName" : "SampleTest.java",
  "issues" : [ {
    "fileName" : "SampleTest.java",
    "className" : "SampleTest",
    "methodName" : "process",
    "type" : "NESTED_LOOP",
    "severity" : "HIGH",
    "line" : 5
  } ],
  "totalIssues" : 1,
  "countsBySeverity" : { "HIGH" : 1 }
}
```

## REST Service

Run the analysis engine as an HTTP service:

```bash
# Build the executable jar and start it (default port 8080)
mvn package
java -jar target/analysis-engine-1.0.0.jar

# ...or on another port if 8080 is taken
java -jar target/analysis-engine-1.0.0.jar --server.port=8091
```

### `POST /api/v1/analyze`

Request:
```json
{ "fileName": "Demo.java", "source": "class Demo { void run(){ /* ... */ } }" }
```

Response `200`:
```json
{
  "fileName": "Demo.java",
  "issues": [
    { "fileName": "Demo.java", "className": "Demo", "methodName": "run",
      "type": "NESTED_LOOP", "severity": "HIGH", "line": 1 }
  ],
  "totalIssues": 1,
  "countsBySeverity": { "HIGH": 1 }
}
```

Errors return `400` with a consistent body:
```json
{ "timestamp": "...", "status": 400, "error": "Bad Request",
  "message": "source: source must not be blank" }
```

- Invalid Java source → `400` (`SourceParseException`)
- Blank `source` → `400` (bean validation)

### API Documentation (Swagger / OpenAPI)
With the service running:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI spec: `http://localhost:8080/v3/api-docs`

### Health
`GET /actuator/health` returns liveness/readiness status (`{"status":"UP", ...}`).

## Testing
44 tests (JUnit 5 + Mockito + Spring Boot Test) cover every rule (including
regression tests for the historical nested-loop false-positive bug), the rule
engine, config loading, AST helpers, the report model, both formatters, the
service, the controller (`@WebMvcTest`), the OpenAPI spec, and a full-stack HTTP
integration test (`@SpringBootTest`). Run with `mvn test`; coverage is reported
via JaCoCo.

## Extending
Add a rule by implementing `CodeRule` and registering it in
`RuleEngine.defaultRules(...)`. Add a new `IssueType` label for it. Thresholds,
if any, belong in `RuleConfig` + `rules.properties`.

## Roadmap
This engine is Phase 1 of a larger platform. Planned next phases (subject to
prioritisation): Spring Boot REST wrapper, GitHub PR/webhook integration,
AI-assisted review, security scanning, and multi-language support.
