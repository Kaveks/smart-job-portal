# API Reference

[← Back to project README](../README.md)

Base URLs are service-specific: `http://localhost:8081` through `http://localhost:8086`.

Unless otherwise noted, endpoints require a valid bearer token. Only signup and login are declared as public endpoints in the shared security configuration.

## User service

| Method   | Endpoint                      | Authorization / behavior                                         |
| -------- | ----------------------------- | ---------------------------------------------------------------- |
| `GET`    | `/`                           | Authenticated basic text endpoint                                |
| `POST`   | `/api/v1/auth/signup`         | Public                                                           |
| `POST`   | `/api/v1/auth/login`          | Public                                                           |
| `GET`    | `/api/v1/users/{id}`          | Authenticated                                                    |
| `GET`    | `/api/v1/users?email={email}` | Authenticated                                                    |
| `GET`    | `/api/v1/users`               | Authenticated; list users                                        |
| `PATCH`  | `/api/v1/users/{id}`          | Authenticated; only the user matching the JWT subject may update |
| `PATCH`  | `/api/v1/users/{id}/suspend`  | `ROLE_ADMIN`                                                     |
| `PATCH`  | `/api/v1/users/{id}/activate` | `ROLE_ADMIN`                                                     |
| `DELETE` | `/api/v1/users/{id}`          | Authenticated; soft delete                                       |

## Company service

| Method   | Endpoint                             | Authorization / behavior                                         |
| -------- | ------------------------------------ | ---------------------------------------------------------------- |
| `GET`    | `/company`                           | Authenticated basic text endpoint                                |
| `POST`   | `/api/v1/companies`                  | `ROLE_EMPLOYER`; owner ID is derived from JWT                    |
| `GET`    | `/api/v1/companies`                  | Authenticated; optional `type`, `industry`, and `status` filters |
| `GET`    | `/api/v1/companies/my`               | `ROLE_EMPLOYER`                                                  |
| `GET`    | `/api/v1/companies/{id}`             | Authenticated                                                    |
| `PATCH`  | `/api/v1/companies/{id}`             | `ROLE_EMPLOYER`; service validates ownership                     |
| `GET`    | `/api/v1/companies/{id}/ownership`   | `ROLE_EMPLOYER`                                                  |
| `GET`    | `/api/v1/companies/{id}/eligibility` | Authenticated                                                    |
| `PATCH`  | `/api/v1/companies/{id}/verify`      | `ROLE_ADMIN`                                                     |
| `PATCH`  | `/api/v1/companies/{id}/deactivate`  | `ROLE_ADMIN`                                                     |
| `PATCH`  | `/api/v1/companies/{id}/suspend`     | `ROLE_ADMIN`                                                     |
| `DELETE` | `/api/v1/companies/{id}`             | `ROLE_EMPLOYER` or `ROLE_ADMIN`; service checks ownership        |

## Job service

| Method   | Endpoint                                          | Authorization / behavior                                                                    |
| -------- | ------------------------------------------------- | ------------------------------------------------------------------------------------------- |
| `GET`    | `/job`                                            | Authenticated basic text endpoint                                                           |
| `GET`    | `/api/v1/jobs`                                    | Authenticated; optional `categoryId` and pageable parameters                                |
| `GET`    | `/api/v1/jobs/search`                             | Authenticated; keyword/category/experience/work-mode/location/salary filters and pagination |
| `GET`    | `/api/v1/jobs/{id}`                               | Authenticated                                                                               |
| `GET`    | `/api/v1/jobs/company/{companyId}`                | Authenticated; forwards the bearer token                                                    |
| `POST`   | `/api/v1/jobs`                                    | `ROLE_EMPLOYER`                                                                             |
| `GET`    | `/api/v1/jobs/company/{companyId}/employer`       | `ROLE_EMPLOYER`                                                                             |
| `PATCH`  | `/api/v1/jobs/{id}`                               | `ROLE_EMPLOYER`; ownership is verified through the company service                          |
| `PATCH`  | `/api/v1/jobs/{id}/status`                        | `ROLE_EMPLOYER`                                                                             |
| `DELETE` | `/api/v1/jobs/{id}`                               | `ROLE_EMPLOYER`                                                                             |
| `GET`    | `/api/v1/job-categories`                          | Authenticated                                                                               |
| `GET`    | `/api/v1/job-categories/{id}`                     | Authenticated                                                                               |
| `GET`    | `/api/v1/job-categories/roots`                    | Authenticated                                                                               |
| `GET`    | `/api/v1/job-categories/{parentId}/subcategories` | Authenticated                                                                               |
| `POST`   | `/api/v1/job-categories`                          | `ROLE_ADMIN`                                                                                |
| `PATCH`  | `/api/v1/job-categories/{id}`                     | `ROLE_ADMIN`                                                                                |
| `PATCH`  | `/api/v1/job-categories/{id}/activate`            | `ROLE_ADMIN`                                                                                |
| `PATCH`  | `/api/v1/job-categories/{id}/deactivate`          | `ROLE_ADMIN`                                                                                |
| `GET`    | `/api/v1/skills`                                  | Authenticated; optional `category` filter                                                   |
| `GET`    | `/api/v1/skills/active`                           | Authenticated                                                                               |
| `GET`    | `/api/v1/skills/{skillId}`                        | Authenticated                                                                               |
| `POST`   | `/api/v1/skills`                                  | Authenticated; no `@AllowedRoles` annotation                                                |
| `PATCH`  | `/api/v1/skills/{skillId}`                        | Authenticated; no `@AllowedRoles` annotation                                                |
| `PATCH`  | `/api/v1/skills/{skillId}/activation`             | Authenticated; no `@AllowedRoles` annotation                                                |
| `GET`    | `/api/v1/job-tags`                                | Authenticated; active tags                                                                  |
| `GET`    | `/api/v1/job-tags/all`                            | `ROLE_ADMIN`; includes inactive tags                                                        |
| `GET`    | `/api/v1/job-tags/{id}`                           | Authenticated                                                                               |
| `POST`   | `/api/v1/job-tags`                                | `ROLE_ADMIN`                                                                                |
| `PATCH`  | `/api/v1/job-tags/{id}`                           | `ROLE_ADMIN`                                                                                |
| `PATCH`  | `/api/v1/job-tags/{id}/activation`                | `ROLE_ADMIN`                                                                                |

## Resume service

| Method                     | Endpoint pattern                              | Authorization / behavior                            |
| -------------------------- | --------------------------------------------- | --------------------------------------------------- |
| `GET`                      | `/resume`                                     | Authenticated basic text endpoint                   |
| `POST`                     | `/api/v1/resumes`                             | Authenticated; creates a resume for the JWT subject |
| `GET`                      | `/api/v1/resumes`                             | Authenticated; lists the candidate's resumes        |
| `GET`                      | `/api/v1/resumes/{resumeId}`                  | Authenticated; ownership is checked                 |
| `PATCH`                    | `/api/v1/resumes/{resumeId}/personal-info`    | Authenticated; ownership is checked                 |
| `PATCH`                    | `/api/v1/resumes/{resumeId}/summary`          | Authenticated; ownership is checked                 |
| `PATCH`                    | `/api/v1/resumes/{resumeId}/default`          | Authenticated; sets the default resume              |
| `DELETE`                   | `/api/v1/resumes/{resumeId}`                  | Authenticated; ownership is checked                 |
| `POST` / `GET`             | `/api/v1/resumes/{resumeId}/education`        | Authenticated resume-section operations             |
| `GET` / `PATCH` / `DELETE` | `/api/v1/education/{educationId}`             | Authenticated resume-section operations             |
| `POST` / `GET`             | `/api/v1/resumes/{resumeId}/work-experiences` | Authenticated resume-section operations             |
| `GET` / `PATCH` / `DELETE` | `/api/v1/work-experiences/{workExperienceId}` | Authenticated resume-section operations             |
| `POST` / `GET`             | `/api/v1/resumes/{resumeId}/projects`         | Authenticated resume-section operations             |
| `GET` / `PATCH` / `DELETE` | `/api/v1/projects/{projectId}`                | Authenticated resume-section operations             |
| `POST` / `GET`             | `/api/v1/resumes/{resumeId}/skills`           | Authenticated resume-section operations             |
| `GET` / `PATCH` / `DELETE` | `/api/v1/resume-skills/{skillId}`             | Authenticated resume-section operations             |
| `POST` / `GET`             | `/api/v1/resumes/{resumeId}/languages`        | Authenticated resume-section operations             |
| `GET` / `PATCH` / `DELETE` | `/api/v1/languages/{languageId}`              | Authenticated resume-section operations             |
| `POST` / `GET`             | `/api/v1/resumes/{resumeId}/certifications`   | Authenticated resume-section operations             |
| `GET` / `PATCH` / `DELETE` | `/api/v1/certifications/{certificationId}`    | Authenticated resume-section operations             |
| `POST` / `GET`             | `/api/v1/resumes/{resumeId}/awards`           | Authenticated resume-section operations             |
| `GET` / `PATCH` / `DELETE` | `/api/v1/awards/{awardId}`                    | Authenticated resume-section operations             |

## Application service

| Method   | Endpoint                                              | Authorization                                  |
| -------- | ----------------------------------------------------- | ---------------------------------------------- |
| `GET`    | `/applications`                                       | Authenticated basic text endpoint              |
| `POST`   | `/api/v1/applications`                                | `ROLE_JOB_SEEKER`                              |
| `GET`    | `/api/v1/applications/{applicationId}`                | `ROLE_EMPLOYER` or `ROLE_JOB_SEEKER`           |
| `GET`    | `/api/v1/applications/my`                             | `ROLE_JOB_SEEKER`                              |
| `GET`    | `/api/v1/applications/jobs/{jobId}`                   | `ROLE_EMPLOYER`                                |
| `GET`    | `/api/v1/applications/companies`                      | `ROLE_EMPLOYER`; optional company filter model |
| `PUT`    | `/api/v1/applications/{applicationId}`                | `ROLE_JOB_SEEKER`                              |
| `PATCH`  | `/api/v1/applications/{applicationId}/status`         | `ROLE_EMPLOYER`                                |
| `DELETE` | `/api/v1/applications/{applicationId}`                | `ROLE_JOB_SEEKER`                              |
| `PATCH`  | `/api/v1/applications/{applicationId}/withdraw`       | `ROLE_JOB_SEEKER`                              |
| `PATCH`  | `/api/v1/applications/{applicationId}/star`           | `ROLE_EMPLOYER`                                |
| `POST`   | `/api/v1/applications/{applicationId}/notes`          | `ROLE_EMPLOYER`                                |
| `GET`    | `/api/v1/applications/{applicationId}/notes`          | `ROLE_EMPLOYER`                                |
| `DELETE` | `/api/v1/applications/{applicationId}/notes/{noteId}` | `ROLE_EMPLOYER`                                |

## Preference service

| Method | Endpoint       | Status                                                        |
| ------ | -------------- | ------------------------------------------------------------- |
| `GET`  | `/preferences` | Basic text response only; no preference domain implementation |
