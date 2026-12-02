# NTG Hire — Hiring Management System (Frontend)

Web application for managing the hiring process: job posting, applications, assessments,
interviews, and offers. It has three user roles, each with its own area of the app:

| Role         | What they do                                                                          |
| ------------ | ------------------------------------------------------------------------------------- |
| **Admin**    | Manages users and roles, monitors recruitment (read-only), reviews the audit log      |
| **Manager**  | Runs recruitment: jobs, hiring processes, applications, assessments, interviews, offers |
| **Employee** | Maintains a profile, browses jobs, applies, and tracks assessments, interviews, offers |

## Tech stack

- [Angular](https://angular.dev) 21 (standalone components, lazy-loaded routes, signals, zoneless)
- [PrimeNG](https://primeng.org) 21 for UI components
- [Tailwind CSS](https://tailwindcss.com) 4 (with `tailwindcss-primeui`)
- [Vitest](https://vitest.dev) for unit tests
- Prettier for formatting

## Getting started

### Prerequisites

- Node.js `^20.19.0`, `^22.12.0`, or `>=24.0.0`
- npm 11 (the project pins `npm@11.9.0` in `package.json`)
- Angular CLI: `npm i -g @angular/cli`

### Install and run

```bash
git clone <repository-url>
cd <repository-folder>
npm install
ng serve
```

Open <http://localhost:4200/>. The app reloads automatically when you change a source file.

> After pulling changes, run `npm install` again in case dependencies changed.
> Restart `ng serve` after editing `angular.json`, `.postcssrc.json`, or `app.config.ts`.

## Scripts

| Command                | Description                                  |
| ---------------------- | -------------------------------------------- |
| `npm start`            | Start the dev server (`ng serve`)            |
| `npm run build`        | Production build into `dist/`                |
| `npm run watch`        | Development build in watch mode              |
| `npm test`             | Run unit tests with Vitest                   |
| `npm run format`       | Format `src/` with Prettier                  |
| `npm run format:check` | Check formatting without changing files      |

## Project structure

```
src/
├── app/
│   ├── core/          # App-wide singletons: guards, interceptors, auth, enums, config
│   ├── shared/        # Reusable UI, pipes, directives, validators, domain models
│   ├── layouts/       # Page shells: auth, admin, manager, employee
│   ├── features/      # Business features (lazy-loaded)
│   │   ├── auth/      # login, register
│   │   ├── admin/     # dashboard, users, recruitment, audit-log
│   │   ├── manager/   # dashboard, jobs, hiring-processes, applications,
│   │   │              # assessments, interviews, offers
│   │   ├── employee/  # dashboard, profile, jobs, applications,
│   │   │              # assessments, interviews, offers
│   │   └── errors/    # not-found, forbidden
│   ├── app.config.ts  # Providers: router, PrimeNG, interceptors
│   ├── app.routes.ts  # Top-level routes (lazy loads each role area)
│   └── app.ts         # Root component
├── environments/      # environment.ts, environment.prod.ts
├── index.html
├── main.ts
└── styles.css         # Tailwind + PrimeNG setup
```

Inside each feature, code is grouped as `pages/`, `components/`, `services/`, and `models/`.

### Where does new code go?

- Used by **one role only** → inside that role's feature folder.
- Used by **several roles** (for example the `Job` and `Application` models) → `shared/`.
- App-wide infrastructure (guards, interceptors, auth) → `core/`. `core` must not import from `features`.

## Routing and access control

Each role has its own URL prefix, a layout, and a guard:

| URL prefix     | Layout           | Allowed role         |
| -------------- | ---------------- | -------------------- |
| `/auth/**`     | `AuthLayout`     | Guests only          |
| `/admin/**`    | `AdminLayout`    | Admin                |
| `/manager/**`  | `ManagerLayout`  | Manager              |
| `/employee/**` | `EmployeeLayout` | Employee             |
| `/errors/**`   | none             | Anyone               |

- `authGuard` checks the user is logged in.
- `roleGuard` checks the user's role against `data: { roles: [...] }` on the route.
- `guestGuard` sends logged-in users away from login and register.
- Unknown URLs go to `/errors/not-found`. Wrong-role access goes to `/errors/forbidden`.

> The frontend only hides what a role should not see. **The backend must enforce permissions
> on every endpoint.**

## Configuration

Environment settings live in `src/environments/`. Production builds use
`environment.prod.ts` through `fileReplacements` in `angular.json`.

Do not commit passwords, tokens, or API keys.

## Code conventions

- **Standalone components** only. Import PrimeNG components in each component's `imports`.
- **Signals** for state (the app runs without `zone.js`).
- **Component files** use the new naming, such as `login/login.ts`, `login.html`, `login.css`.
- **Path aliases** (if enabled in `tsconfig.json`): `@core/*`, `@shared/*`, `@features/*`,
  `@layouts/*`, `@env/*`. Use relative imports inside the same feature.
- **Styling:** Tailwind utility classes first, PrimeNG components for complex controls.
  Tailwind classes are sorted automatically by Prettier.
- **Formatting:** Prettier (`printWidth: 100`, single quotes) and `.editorconfig`
  (2 spaces, LF line endings). Format on save is enabled in `.vscode/settings.json`.

### Recommended VS Code extensions

Open the project in VS Code and accept the recommended extensions (listed in
`.vscode/extensions.json`): Angular Language Service, Prettier, ESLint, EditorConfig, and
Tailwind CSS IntelliSense.

## Working as a team

1. **Never commit directly to `main`.** Create a branch for each task:
   ```bash
   git checkout main
   git pull origin main
   git checkout -b feature/manager-jobs
   ```
2. Commit small and often, with clear messages:
   `feat: add jobs list page`, `fix: role guard redirect`, `chore: update dependencies`.
3. Push your branch and open a **Pull Request**. At least one teammate reviews it before merging.
4. Pull the latest `main` before you start work each day.
5. Split work by folder where possible (for example, one person per role area) to reduce
   merge conflicts. Agree before editing shared files such as `app.routes.ts`, `core/`, and
   `shared/`.

### Branch naming

| Prefix      | Use for                  | Example                    |
| ----------- | ------------------------ | -------------------------- |
| `feature/`  | New functionality        | `feature/employee-profile` |
| `fix/`      | Bug fixes                | `fix/login-redirect`       |
| `chore/`    | Tooling, config, cleanup | `chore/update-primeng`     |

## Building

```bash
ng build
```

The production build is written to `dist/`.

## Running unit tests

```bash
ng test
```

Tests use [Vitest](https://vitest.dev/). Name test files `*.spec.ts` and keep them next to the
code they test.

## Current status

- Folder structure and all routes are in place.
- Page components are placeholders to be built.
- `AuthService` is a temporary stub that stores the user in `localStorage`. Replace it with
  real login and token handling when the backend API is ready.

## Additional resources

- [Angular CLI Overview and Command Reference](https://angular.dev/tools/cli)
- [PrimeNG documentation](https://primeng.org)
- [Tailwind CSS documentation](https://tailwindcss.com/docs)