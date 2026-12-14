# SmartProject API contract – stage 4
Base: http://localhost:8081/api/v1. JSON UTF-8; dates ISO yyyy-MM-dd, timestamps UTC ISO-8601. UI origin http://localhost:3001. Bearer JWT; refresh cookie HttpOnly, CSRF token for login/refresh/logout. Password reset email is deferred until SMTP configured. All IDs are numeric. Responses: {success,code,message,data}; errors may include fieldErrors. Lists use page (0-based), size (1..100), sort allowlist. HTTP 201 create; 400 malformed/validation; 401 unauthenticated; 403 unauthorized; 404 nonexistent or concealed project; 409 invalid transition/version conflict/duplicate; 503 AI unavailable. Never take actor ID or permissions from request. Optimistic writes carry version; child collection writes check project state and lock parent project inside transaction when required.

## Authorization
Global ADMIN manages accounts/catalogs, not business records by default. DIRECTOR sees portfolio aggregates and approval details, approves project/closure and expenses; does not inherit ordinary project write permissions. PROJECT_CREATOR creates project and becomes PM. Project roles are PM, LEADER (team scope), MEMBER (assigned work), STAKEHOLDER (shared documents and explicitly shared acceptance/overview only). Active membership required; scope derives from authenticated user. Closed/cancelled projects read-only. Project lock serializes structural mutations, dependency cycle check and status changes. Lock user row for overlapping time intervals across projects. Do not expose internal documents to stakeholder or to AI on their behalf.

## Endpoints
In paths below P = /projects/{projectId}, T = P/tasks/{taskId}. All paths relative to base.

| Method | Path | Input / purpose | Authority |
|---|---|---|---|
| GET | /auth/csrf | CSRF token | public |
| POST | /auth/login | email,password | public + CSRF |
| POST | /auth/refresh | refresh cookie | CSRF |
| POST | /auth/logout | refresh cookie | CSRF |
| GET | /auth/me | identity, global roles | authenticated |
| POST | /auth/change-password | currentPassword,newPassword | authenticated |
| GET,POST | /admin/users | search/create | ADMIN |
| PATCH | /admin/users/{id} | profile,status,roleIds | ADMIN |
| GET,POST | /admin/departments | list/create | ADMIN |
| PATCH | /admin/departments/{id} | name,active | ADMIN |
| GET,POST | /admin/skills | list/create | ADMIN |
| PUT | /admin/users/{id}/skills | skillId,proficiency,experienceMonths array | ADMIN |
| GET | /projects | scoped list | authenticated |
| POST | /projects | code,name,objective,method,startDate,endDate,budget,priority,description,scopeText | PROJECT_CREATOR |
| GET | P | scoped project detail and capabilities | authorized |
| PATCH | P | editable fields,version | PM, DRAFT/PLANNING |
| POST | P/transitions | targetStatus,reason,version | according to transition matrix |
| GET,POST | P/teams | list/create | scoped read / PM write |
| GET,POST | P/members | list/add userId,teamId,projectRole,allocationPercent | scoped read / PM write |
| PATCH | P/members/{userId} | role/team/allocation/active | PM |
| GET,POST | P/milestones | list/create name,dueDate,required | scoped read / PM write |
| PATCH | P/milestones/{id} | name,dueDate,required,achieved | PM |
| GET,POST | P/epics | list/create | scoped read / PM or leader write |
| GET,POST | P/tasks | filter/create | scoped read / PM or leader write |
| GET,PATCH | T | detail/edit fields,version | scoped read / PM or leader write |
| POST | T/assignment | assigneeId,reviewerId,version | PM or leader |
| POST | T/transitions | targetStatus,reason,version | scoped assignee or reviewer/manager |
| PATCH | T/progress | progress,version | assigned member or manager |
| POST | T/archive | version | PM/leader; reject linked unfinished work |
| GET,POST | T/dependencies | list/add predecessorId | scoped read / PM or leader write |
| DELETE | T/dependencies/{predecessorId} | remove relation | PM or leader |
| GET,POST | T/checklists | list/add title,required | scoped read / PM or leader write |
| PATCH | T/checklists/{id} | completed | assignee or manager |
| GET,POST | T/comments | list/add content | scoped internal member |
| GET | T/history | list events | scoped internal member |
| GET | P/board | grouped task list | scoped internal member |
| GET | P/gantt | tasks,dependencies,milestones | scoped internal member |
| GET,POST | P/sprints | list/create name,goal,startDate,endDate | scoped read / PM or leader write |
| PATCH | P/sprints/{id} | dates,goal,version | PM or leader |
| PUT | P/sprints/{id}/tasks | taskIds,version | PM or leader |
| POST | P/sprints/{id}/start | version | PM or leader |
| POST | P/sprints/{id}/complete | version,destinationSprintId nullable | PM or leader |
| GET | P/sprints/{id}/burndown | daily snapshots (no fabricated history) | scoped member |
| GET | P/resources | fromDate,toDate; project workload | PM or leader |
| GET,POST | P/time-entries | list/create taskId,startAt,endAt,description | own / manager scoped read |
| POST | P/time-entries/start | taskId | assigned member |
| POST | P/time-entries/{id}/stop | description | owner |
| GET,POST | P/timesheets | list/create weekStart | owner / PM scoped read |
| POST | P/timesheets/{id}/submit | version | owner |
| POST | P/timesheets/{id}/review | decision,reason,version | PM, not owner |
| GET,POST | P/expenses | list/create categoryId,title,amount,expenseDate | PM/director read; internal member create |
| POST | P/expenses/{id}/submit | version | owner |
| POST | P/expenses/{id}/review | decision,reason,version | PM/director, not owner |
| GET,POST | P/risks | list/create title,probability,impact,ownerId,mitigation | scoped internal member |
| PATCH | P/risks/{id} | fields,status,decisionReason,version | PM/leader or owner within scope |
| GET,POST | P/documents | list/create metadata | authorized / PM or leader write |
| POST | P/documents/{id}/versions | multipart file | PM or leader |
| GET | P/documents/{id}/versions/{versionId}/download | binary | authorized visibility |
| GET | /notifications | own | authenticated |
| PATCH | /notifications/{id}/read | mark read | owner |
| GET | /dashboard | scoped aggregates | authenticated |
| GET | /reports/portfolio | portfolio aggregates | DIRECTOR |
| GET | P/reports | project aggregates | PM/leader/director scoped |
| GET | /my-tasks | assigned tasks | authenticated |
| POST | P/ai/plan | goal, duration, teamSize | PM |
| POST | T/ai/assignment | no client candidate IDs | PM or leader |
| POST | T/ai/estimate | complexity | PM or leader |
| POST | P/ai/insights | server gathers authorized aggregates | PM/leader/director |
| POST | P/ai/chat | query | internal scoped user; optional later |

## Example
POST /projects/1/tasks
```json
{"title":"Xây dựng API đơn hàng","taskType":"TASK","priority":"HIGH","assigneeId":4,"reviewerId":3,"teamId":1,"epicId":2,"sprintId":1,"estimatedHours":16,"storyPoints":5,"status":"TODO","startDate":"2026-12-15","dueDate":"2026-12-19"}
```
201 response:
```json
{"success":true,"code":"SUCCESS","message":"Tạo công việc thành công","data":{"id":10,"projectId":1,"taskCode":"ECOM-009","status":"TODO","progress":0,"version":0}}
```
POST /projects/1/tasks/10/transitions: {"targetStatus":"IN_PROGRESS","version":0}. Server checks assignee, project status, predecessor completion, version. Atomic update, history and notification.

## Lifecycle
Project: DRAFT→PENDING_APPROVAL (PM); PENDING_APPROVAL→PLANNING/DRAFT (director, return reason); PLANNING→IN_PROGRESS (PM); IN_PROGRESS↔ON_HOLD (PM, reason); IN_PROGRESS→ACCEPTANCE (PM, required tasks/milestones, expenses, risks, documents); ACCEPTANCE→COMPLETED/IN_PROGRESS (authorized director, reason on return; stakeholder signoff if assigned requirement); COMPLETED→CLOSED (director); cancel from DRAFT/PLANNING/IN_PROGRESS with authorized PM and reason. No writes to closed/cancelled. Task: BACKLOG→TODO→IN_PROGRESS; IN_PROGRESS→BLOCKED/IN_REVIEW; BLOCKED→IN_PROGRESS; IN_REVIEW→DONE/IN_PROGRESS; DONE→TODO (manager with reason). Reviewer not assignee; verify required subtasks/checklists. Reopening predecessor with started successor is rejected until plan repaired (stricter than warning-only proposal to preserve dependency invariant). Progress 100 reserved for DONE. No self or circular parent/dependency links. Sprint: PLANNED→ACTIVE→COMPLETED; PLANNED→CANCELLED; lock project and check SCRUM, one active; move unfinished tasks to backlog or planned same-project sprint. Store initial commitment and daily snapshots; never fabricate past metrics. Timesheet: DRAFT→SUBMITTED→APPROVED/RETURNED→DRAFT. Expense: DRAFT→PENDING→APPROVED/REJECTED. Risk score probability × impact; acceptance requires reason. 

## Calculation and scope
Project progress = weighted leaf-task progress (hours), no double counting parents; zero work = 0%. Overdue = due_date before local today, not DONE and not archived. For workload use remaining estimated hours distributed across overlapping planned working days, then compare with capacity; allocation percent is planning target, not a hard limit. For demo first version may use all remaining hours as backlog workload, labeled accordingly. Cost actual = APPROVED only. AI skill score from user_skills vs task_skills; availability based on workload; experience months normalized with explicit cap. All AI suggestions require human confirmation. AI service uses internal service token; no direct browser access.
