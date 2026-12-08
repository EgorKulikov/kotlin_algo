---
name: commit-contests
description: Commit uncommitted competitive-programming contests under archive/, one commit per contest, with message "(contest) &lt;name&gt;" — or, for the "Kattis" and "Library Checker" pseudo-contests, move into archive/&lt;judge&gt;/&lt;date&gt;/ and commit as "(archive) &lt;judge&gt;". Contests that are still running (per clist.by) are not pushed now but scheduled for 5 minutes after they end. Then push.
---

# Commit Contests

Use when the user wants to commit accumulated contest solutions sitting in
the working tree under `archive/`.

Solutions must not become public while the contest is still running, so
every regular contest is checked against clist.by first; a running contest is
committed and pushed by a timer 5 minutes after its end instead of now.

This needs the project to be a git repository with a remote to push to. If
`git rev-parse --show-toplevel` fails, or there is no upstream, say so and
stop: do not create the repository or the remote yourself.

## Layout

CHelper archives each contest at `archive/YYYY.MM/<date> - <contest name>/`.
It holds the solutions (`.kt`, sometimes `.java`) with the `.json` of each
task, either directly or in one directory per task (with its tests, checker
and generator). `<date>` is `YYYY.MM.DD`. Contest name is everything in the
leaf directory after the `<date> - ` prefix; it usually starts with the judge.
Example:

```
archive/2026.12/2026.12.06 - Codeforces - Kotlin Heroes- Practice 15/
     HNProblemsDuringKDays.kt   H. N Problems During K Days.json   ...
```

→ contest name: `Codeforces - Kotlin Heroes- Practice 15`.

## Scripts (in this skill's `scripts/` directory, run from the repo root)

- `python3 .claude/skills/commit-contests/scripts/contest_end.py "<dir name>"`
  looks the contest up on clist.by (contests starting within ±2 days of the
  directory date, or within the month for `YYYY.MM` names; matched on name
  tokens, round numbers must agree) and prints one JSON line:
  `{"status": "ended"|"running"|"unknown", "event", "resource", "end",
  "commit_at", "seconds_until_commit", "reason"}`. `commit_at` is the end
  plus 5 minutes, UTC. Credentials: `clist_user=` and `clist_key=` lines in
  the repo's git-ignored `creds.txt`, or in
  `~/.config/commit-contests/creds.txt` (shared by every project with this
  skill), or `CLIST_USERNAME`/`CLIST_API_KEY`; the key comes from
  https://clist.by/api/v4/doc/ ("API key available here").
- `sh .claude/skills/commit-contests/scripts/schedule_commit.sh "<commit_at>" "<dir>/" "(contest) <name>"`
  schedules `commit_now.sh` for that moment; prints the unit name.
  `commit_now.sh <repo> <dir> <msg>` does `git add -- <dir>`,
  `git commit -m <msg> -- <dir>` (only that directory, whatever else is
  staged), `git push`, and logs to `.git/commit-contests.log`; it exits
  quietly when there is nothing to commit.

## Procedure

1. **Find candidate contests.** Run:
   ```bash
   git status --short --untracked-files=all 2>/dev/null \
     | grep -E '^(\?\?|A | M) "?archive/[0-9]{4}\.[0-9]{2}/' \
     | sed -E 's|^[A-Z? ]+ "?(archive/[0-9]{4}\.[0-9]{2}/[^/]+/).*|\1|' \
     | sort -u
   ```
   This yields each candidate contest directory exactly once, whether its
   files are untracked or staged. Empty result → nothing to do; tell the
   user and stop. Names containing non-ASCII characters come out quoted and
   escaped (`"... Round #28 \342\200\224 Eolymp/"`); list the real directory
   with a glob (`ls -d "archive/2026.11/2026.11.15"*/`) before using it.

2. **Reset the index** so each contest commit can be staged in isolation:
   ```bash
   git reset --quiet
   ```
   This unstages everything but leaves the working tree untouched. Any
   non-contest changes that were previously staged stay in the working
   tree and will need re-staging by the user afterwards — mention this
   if `git status` shows tracked-file modifications.

3. **For each contest directory in order**, decide and act. Two cases:

   **a. Judge pool** — when `<name>` is exactly `Kattis` or
   `Library Checker`, the contents are loose problem solutions that
   belong in the long-lived `archive/<name>/` pool, organized by date. No
   end-time check. Move first, then commit with `(archive) <name>`:
   ```bash
   mkdir -p "archive/<name>"
   # Move into archive/<name>/<date>/ — `<date>` is the YYYY.MM.DD prefix
   # taken from the source directory name.
   git mv "archive/YYYY.MM/<date> - <name>" "archive/<name>/<date>"
   # If the source directory is untracked (not in the index), `git mv`
   # will refuse — fall back to a plain `mv` followed by `git add`:
   #   mv "archive/YYYY.MM/<date> - <name>" "archive/<name>/<date>"
   #   git add "archive/<name>/<date>/"
   git commit -m "(archive) <name>" --quiet
   ```
   If `archive/<name>/<date>` is already there (more problems archived on
   the same day), move the files into it instead of the directory.

   **b. Regular contest, check its end time first:**
   ```bash
   python3 .claude/skills/commit-contests/scripts/contest_end.py "<date> - <name>"
   ```
   - `"status": "ended"` (or `"unknown"`) → stage in place and commit with
     `(contest) <name>`:
     ```bash
     git add "archive/YYYY.MM/<date> - <name>/"
     git commit -m "(contest) <name>" --quiet
     ```
     For `unknown`, still commit (the user runs this after contests), but
     say so in the report with the `reason` (no clist entry for that judge,
     or missing credentials with the instructions above).
   - `"status": "running"` → do **not** commit it now. Schedule it:
     ```bash
     sh .claude/skills/commit-contests/scripts/schedule_commit.sh "<commit_at>" "archive/YYYY.MM/<date> - <name>/" "(contest) <name>"
     ```
     and report the event name, its end, and the scheduled time (UTC and
     the user's local time via `date -d "<commit_at>"`).

   A directory whose name gives no contest (`<date> - unsorted`, or a name
   that is only a judge) is not a contest to look up: ask the user what it
   is instead of committing it under that name.

   Always quote paths — directory names contain spaces. The contest-name
   commit message uses the name verbatim, judge prefix included.

4. **Push** (only if something was committed now):
   ```bash
   git push
   ```

5. **Report.** Show the new commit hashes (one line each), the push output,
   and the scheduled commits with their times. Example:
   ```
   e6af61e (contest) Codeforces - Kotlin Heroes- Practice 15
   84f1c20 (archive) Kattis
   scheduled: (contest) Codeforces - Kotlin Heroes- Episode 15 at 2026-12-10 17:40 UTC (18:40 local), unit commit-contest-...
   ```
   Also point at the remaining tracked modifications that were left
   unstaged, if any.

## Notes and pitfalls

- **Never use `git add -A`** or `git add .` — those would sweep in
  unrelated changes (tasks in progress under `src/main/kotlin/tasks`,
  `output/`, `chelper.properties`, in-progress edits of the library, and
  files that must never be public such as `.submitter_cookies.json` and
  `creds.txt`). Only the contest directory should be staged.
- **One contest per commit, always.** Even if the user has dozens of
  contests sitting in the working tree, each gets its own commit.
- The `archive/` tree is outside the source roots, so these commits do not
  affect the build. No need to run gradle or tests. Tests that archiving
  wrote to the test directory (`testDirectory` in `chelper.properties`,
  when `enableUnitTests` is on) are not part of a contest commit: mention
  them in the report if `git status` shows them.
- If a contest directory holds no `.kt` or `.java` file, skip it and warn
  the user — that's almost certainly an accident.
- If the push fails (e.g., non-fast-forward), report the error and stop;
  don't attempt force-push.
- On WSL the schedule is a Windows scheduled task (`wsl.exe -d Ubuntu --
  /bin/sh .git/commit-contests/<unit>.sh`), which fires even if the WSL
  instance is down and deletes itself after running; elsewhere a
  `systemd --user` timer (those die with the WSL instance, which is why
  Windows tasks are preferred). Inspect with `powershell.exe -NoProfile
  -Command "Get-ScheduledTask -TaskName 'commit-contest-*' | Format-Table
  TaskName,State"`, cancel with `Unregister-ScheduledTask -TaskName '<unit>'
  -Confirm:$false`; `.git/commit-contests.log` records what ran. Whatever the
  backend, re-running this skill after the contest commits anything that was
  missed (the check then says `ended`), so a lost job costs nothing.
- clist.by allows 10 API requests per minute. `contest_end.py` caches each
  lookup window for 15 minutes under `~/.cache/commit-contests` and retries
  on 429, so a batch of contests is fine. `contest_end.py --list [host]
  "<dir name>"` prints the candidates in the window when a match looks wrong.
- Known coverage (2026-12): Codeforces, CodeChef, AtCoder ABC/ARC/AGC/AHC,
  Universal Cup, Eolymp Basecamp, SamCoding, Repovive and Advent of Code
  (listed per day) are on clist; AtCoder Weekday Contest (Beta) rounds are
  not and come back `unknown`, which is fine since they are over long before
  the archive step.
