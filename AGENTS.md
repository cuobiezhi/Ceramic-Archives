# Glaze Archive development guidance

## Design skill (opt-in)
Taste Skill 2.5.1 is pinned as a Git submodule. See [setup and usage](docs/taste-skill.md). For explicitly requested UI design or redesign tasks, use the project-local `design-taste-frontend` skill after initializing the submodule and reviewing the relevant upstream instructions. Do not run third-party scripts or hooks without reviewing their behavior and obtaining any required permissions.

This is an offline Android archive app, not a marketing website. Adapt applicable typography, layout, accessibility, and interaction principles to mobile WebView workflows; do not introduce marketing sections, unnecessary animation, remote assets, or tracking. Preserve the existing sample identifier conventions, data schema, backup compatibility, package ID, and app functionality unless the user asks for changes. Do not redesign the current UI merely because the skill is present.

The skill is development-only: do not add it to Android app assets, Gradle dependencies, or runtime network permissions.

Impeccable is also available for explicitly requested interface design and review work. See [project setup](docs/impeccable.md). The same offline, development-only and hook restrictions apply.
