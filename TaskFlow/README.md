# TaskFlow – Project and Task Management System
CS/IT OOPROG21 Final Project (System #15) · Java + Java Swing · no external libraries

## Problem and purpose
Small teams often track work in chats or paper lists, so deadlines are missed and nobody knows how far a project has progressed.
TaskFlow lets a project manager create projects, add team members, assign tasks with due dates and priorities, move tasks through a
workflow, and generate progress and overdue reports.
**Intended users:** project managers and team members of small teams.

## Objectives
1. Apply OOP (classes, objects, constructors, encapsulation, ArrayList) to a practical problem.
2. Provide a user-friendly Swing GUI with validation and clear messages.
3. Give managers useful reports (project progress, overdue tasks, team workload, status summary).

## Workflow
Add team members → Create a project → Add tasks (assign, due date, priority) →
**To Do → In Progress → In Review → Done** (allowed back-steps: In Progress→To Do, In Review→In Progress, Done→In Progress) →
View dashboard / generate reports → Mark project Completed (only when all its tasks are Done).

## Major features
| Feature | Description |
|---|---|
| Dashboard | Totals, per-project progress bars, tasks overdue or due within 7 days |
| Projects | Add / view / search / update / delete; unique names; dates validated |
| Team Members | Add / view / search / update / delete; unique valid email; choose a managed role or enter an individual role |
| Settings | Choose themes, resize the sidebar, manage roles and configure per-role menu access; select the active team member for the current session |
| Tasks | Add, assign, update, delete; filter by project/status/priority/assignee/keyword; sort; overdue-only and hide-completed check boxes |
| Status workflow | "Next Step" and "Mark Done" buttons; invalid status jumps are rejected |
| Reports | Project Progress, Overdue Tasks, Team Workload, Task Status Summary; save as .txt |
| Persistence | Projects, roles, role access, members and tasks auto-saved to `taskflow-data.txt` using a temporary file and replace; read/write failures are reported without silently replacing saved data |

## Business rules (validation)
* Required fields, max lengths, valid dates (yyyy-MM-dd), valid email format.
* Duplicate project names, duplicate emails, duplicate task titles inside one project are rejected.
* New task due date cannot be in the past or after the project's due date.
* A project with tasks cannot be deleted; a team member with assigned tasks cannot be deleted; Done tasks cannot be deleted.
* A project can be Completed only when every task is Done; tasks cannot be added to a Completed project.
* Done = 100%, To Do = 0%, and 100% progress is only allowed when the status is Done.
* At least one role must retain Settings access so role permissions can be managed.

Role-based sidebar access is a local session convenience, not secure authentication: users can select a team member without credentials.

## Classes and responsibilities
| Class | Responsibility |
|---|---|
| `Project`, `TeamMember`, `Task` | Model/entity classes (private fields, constructors, getters/setters) |
| `Priority`, `TaskStatus`, `ProjectStatus` | Enums; `TaskStatus` also defines the valid workflow transitions |
| `TaskManager` | Business logic: ArrayLists, add/search/update/delete, rules, statistics, change notifications |
| `ReportGenerator` | Builds the text reports |
| `Validator` | Reusable input validation |
| `ValidationException` | Custom exception for invalid input / broken rules |
| `DataStore` | Saves/loads records to a file |
| `SampleData` | Fictional demo data for the first run |
| `Theme` | Colours, fonts, styled buttons/tables, message dialogs |
| `MainFrame` | Main window with sidebar navigation (CardLayout) |
| `DashboardPanel`, `ProjectPanel`, `TeamPanel`, `TaskPanel`, `ReportPanel` | One GUI screen each (no business logic inside) |
| `Main` | Program entry point |

```
Main → MainFrame → Panels ──uses──► TaskManager ──► Project / TeamMember / Task (ArrayLists)
                                       ├─► Validator, ValidationException
                                       ├─► DataStore (file)       └─► ReportGenerator
```

## How to run
Requires JDK 11 or newer.
* Windows: double-click `run.bat`
* Mac/Linux: `./run.sh`
* Or manually: `javac -d out src/*.java` then `java -cp out Main`

To start with fresh sample data, delete `taskflow-data.txt`.

## Still to do for the hard copy (your group)
* Title page, members' roles/contributions, screenshots of each window, sample report printouts.
* Print the rubric, evaluation sheet and the **AI Usage Declaration Form**, and fill it in honestly.
* Create the GitHub repo, add all members as collaborators, and have **every member commit** their own work.
