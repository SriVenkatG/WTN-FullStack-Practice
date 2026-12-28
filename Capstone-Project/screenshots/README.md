# Capstone execution evidence

GitHub Actions builds all applications, starts MySQL and Kafka, runs the real REST workflow, tests the React frontend in Chromium, and captures actual screenshots, a downloaded PDF ticket, and test/SQL transcripts. The workflow commits evidence only after the checks pass. The `RUN-REPORT.md` file summarizes a successful run when it has been generated.

No image-generation service is used for execution screenshots. Some command output is rendered as clearly labeled readable browser reports. The payment screen and payment references explicitly indicate test mode.
