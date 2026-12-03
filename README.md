# AutoDev — Reviewed AI Code Changes (PS08)

AutoDev turns routine tasks from a GitHub repository into a reviewable draft pull request. It plans work, generates a bounded structured patch, checks the project in an isolated workspace and requires a human approval before publishing. It does not merge pull requests.

> **Prototype scope:** this project does not call an LLM yet. A routine change proposal is supplied as bounded `changes` entries in `tasks.json`; AutoDev validates, previews, tests and routes those changes through human review. An LLM provider can be integrated later behind the same structured patch boundary.

## Stack and setup
- Java 21, Spring Boot 3.4.5, Spring Web, Spring Data JPA, Jakarta Validation
- H2 file database; static frontend served by Spring Boot (no separate frontend build)
- JSON Schema validation and GitHub REST API for draft PR creation

Prerequisites: JDK 21+, Maven 3.9+, Git. Workspace checks also require Maven and Git on the AutoDev server.

```bash
mvn spring-boot:run
```
Open http://localhost:8080. H2 console: http://localhost:8080/h2-console; JDBC URL `jdbc:h2:file:./data/autodev`, user `sa`, blank password.

For publishing set a GitHub token on the server, never in browser code or Git:
```bash
# Linux/macOS
export GITHUB_TOKEN=github_pat_your_token
mvn spring-boot:run
# PowerShell
$env:GITHUB_TOKEN="github_pat_your_token"
mvn spring-boot:run
```
Use a disposable repo for demos. Token needs repository contents read/write and pull-request permissions.

## Task import format
```json
{"tasks":[{"taskId":"TASK-1","title":"Add a health endpoint","description":"Expose a simple endpoint.","priority":1,"prerequisites":[],"changes":[{"op":"add","path":"docs/health.md","value":"# Health endpoint\n"}]}]}
```
Lower numeric priority means higher priority. Prerequisites reference `taskId` values in the same project. `changes` is optional; operations are `add`, `replace` and `remove`; add/replace require a string value.

## Safety controls
1. JSON Schema validation; 2. prerequisite-aware priority planning; 3. active-run duplicate guard; 4. patch operation/content/path bounds; 5. clean per-run Git clone; 6. fixed Maven test command, timeout and bounded logs; 7. kill switch; 8. dry run and explicit review decision; 9. draft PR only after approval and passing tests.

Fixed workspace command: `mvn -B -ntp -Dstyle.color=never test`.

## API
- Projects: `POST/GET /api/projects`, `GET /api/projects/{id}`
- Tasks: `POST /api/projects/{id}/tasks/import`, `GET /api/projects/{id}/tasks`
- Plan: `GET /api/projects/{id}/plan`
- Runs: `POST /api/projects/{id}/runs`, `GET /api/projects/{id}/runs`, `GET /api/runs/{id}`, `GET /api/runs/{id}/events`
- Patch: `POST/GET /api/runs/{id}/patch`
- Workspace: `POST /api/runs/{id}/workspace-check`, `POST /api/workspace/kill-switch`
- Review: `POST /api/runs/{id}/dry-run`, `POST /api/runs/{id}/approve`, `GET /api/runs/{id}/audit`
- GitHub: `POST /api/runs/{id}/publish`

See `CONTRIBUTION_PLAN.md` for the no-conflict merge order and per-teammate ownership.
