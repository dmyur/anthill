# Anthill glossary

Use these terms in code, documentation and logs. Update this glossary when we
agree on a new concept or change the meaning of an existing one.

| Term | Meaning in Anthill |
| --- | --- |
| **Anthill** | The product and the project that builds it. |
| **Server** | The executable Scala monolith. It owns the process lifecycle, starts the HTTP listener and manages shared resources. |
| **Application** | A cohesive set of business use cases within the server. The application layer coordinates domain logic and effects. |
| **Domain** | The business concepts, rules and invariants that govern interviews and matching. |
| **Adapter** | Code that translates between Anthill and an external protocol, channel or service, such as HTTP, Telegram or an inference provider. |
| **Agent** | The planned recruitment component that will interview job seekers and use what it learns to match them with vacancies and agencies. |
| **Candidate** | A person seeking work who can interact with the agent through channels such as Telegram and WhatsApp. |
| **Partner** | An individual or organization authorized to publish and manage vacancies through Anthill, either directly or on behalf of an employer. |
| **Employer** | The individual or organization offering the job. |
| **Recruiter** | A person who manages recruitment on behalf of a partner. |
| **Administrator** | A person who operates the Anthill platform. |
| **Webhook** | A mechanism for a provider to deliver events to an HTTP endpoint on the server. The endpoint's address is its callback URL. |

## Partners and employers

When an agency publishes vacancies for several companies, the agency is the
partner and each company is the employer for its own vacancies. A company that
publishes its own vacancies fills both roles. An independent recruiter can also
be a partner.

Use `Partner` for the domain concept and `/partner` for the planned
[HTTP and MCP interfaces](http.md#planned-interfaces).

## Choosing a name

Use **server** when discussing what we build, deploy, start or stop. Reserve
**application** for use cases. Name each group by its purpose, such as
interviewing or matching. Qualify **client** when referring to software, for
example a web client, mobile client or MCP client.

Keep established library names such as Cats Effect's `IOApp` and http4s's
`HttpApp`. An `HttpApp` is an HTTP request handler. Use `httpApp` for a local
value of that type when a more specific name would add little.

For example, the server can start once and host many interviews. Each interview
has its own lifecycle. The [logging guide](logging.md#name-an-event) explains
how to make that distinction visible in logs.
