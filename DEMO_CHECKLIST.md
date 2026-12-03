# AutoDev demo checklist

## Setup
- Use a disposable GitHub repo with the configured base branch and a pom.xml.
- Start the service with GITHUB_TOKEN set on the backend; never expose or commit the token.
- Create the project, import valid tasks and show invalid task JSON rejection.

## Workflow
- Build a plan and show prerequisite order beating a dependent's higher priority.
- Queue twice; active duplicates should be skipped.
- Copy the full run UUID from run history; generate the patch and inspect the diff.
- Run isolated workspace tests; show fixed Maven command, bounded logs and result. Demonstrate kill switch if time allows.
- Create dry run; approve as a reviewer; inspect audit history; create and open a draft PR.
- Point out that AutoDev creates a draft PR only. Merge remains a human action.

## Safety checks
- Try patch path ../../outside.txt and show rejection.
- Try publishing before approval (or after rejection) and show server denial.
- Start without GITHUB_TOKEN and show publishing is rejected before a GitHub request.
