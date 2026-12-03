# Documentation

This folder contains project-level documentation, architecture notes, and delivery guidance for Scam Shield.

## Documents

- [`project-overview.md`](project-overview.md) describes the system components and their boundaries.
- [`devops.md`](devops.md) documents the GitHub Actions CI checks, CodeQL and dependency review, release and Firebase Hosting workflows, environment setup, required repository settings, and test instructions.
- [`project-and-devops-writeup.md`](project-and-devops-writeup.md) provides a report-style overview of the project, architecture, DevOps approach, testing, security considerations, and prototype limitations.

## DevOps summary

The updated DevOps branch includes automated Python tests with an 80% coverage threshold, Android unit and emulator instrumentation tests, dependency review, and CodeQL scanning. It also adds workflows for signed Android releases, manually approved Firebase Hosting deploys and rollbacks, and scheduled Hosting availability checks. See [`devops.md`](devops.md) for workflow details and the GitHub environment, secret, and branch-protection settings that an administrator must configure before production use.

## Repository conventions

- The root `README.md` is the primary user-facing project guide and links to the report and DevOps documentation.
- Android application source code is kept under `app/`.
- Keep implementation details in the codebase and reference them from the relevant documentation.
