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

## Choosing a name

Use **server** when discussing what we build, deploy, start or stop. Reserve
**application** for use cases. Name each group by its purpose, such as
interviewing or matching. Use **web client** and **mobile client** for the
interfaces job seekers will use.

Keep established library names such as Cats Effect's `IOApp` and http4s's
`HttpApp`. An `HttpApp` is an HTTP request handler. Use `httpApp` for a local
value of that type when a more specific name would add little.

For example, the server can start once and host many interviews. Each interview
has its own lifecycle. The [logging guide](logging.md#name-an-event) explains
how to make that distinction visible in logs.
