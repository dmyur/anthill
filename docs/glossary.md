# Anthill glossary

Use these terms in code, documentation and logs. Update this glossary when we
agree on a new concept or change the meaning of an existing one.

| Term | Meaning in Anthill |
| --- | --- |
| **Anthill** | The product and the project that builds it. |
| **Server** | The executable Scala monolith. It owns the process lifecycle, starts the HTTP listener and manages shared resources. |
| **Application** | A cohesive set of business use cases within the server. The application layer coordinates domain logic and effects. |
| **Domain** | The business concepts, rules and invariants that govern candidate profiles, vacancies and matching. |
| **Adapter** | Code that translates between Anthill and an external protocol, channel or service, such as HTTP, Telegram or an inference provider. |
| **Agent** | The planned component that gathers information through conversation and helps candidates find relevant vacancies and recruiting agencies. |
| **User** | A person interacting with Anthill. |
| **Candidate** | The person seeking work, who may be someone the user is helping. |
| **Candidate profile** | Information about a candidate, including their experience, skills and job preferences. |
| **Channel** | A way to interact with Anthill, such as Telegram or WhatsApp. |
| **Conversation** | A series of exchanges between a user and the agent with its own context. |
| **Partner** | An individual or organization authorized to publish and manage vacancies through Anthill, either directly or on behalf of an employer. |
| **Employer** | The individual or organization offering the job. |
| **Recruiter** | A person who manages recruitment on behalf of a partner. |
| **Administrator** | A person who operates the Anthill platform. |
| **Webhook** | A mechanism for a provider to deliver events to an HTTP endpoint on the server. The endpoint's address is its callback URL. |

## Users, conversations and profiles

One user can have several conversations in progress, including across different
channels. A user can manage their own candidate profile and profiles for friends
or relatives. For example, someone might discuss their own job search on Telegram
while helping a sibling update their preferences on WhatsApp.

Keep three questions separate when designing a use case. Who is acting? Which
conversation provides the context? Whose profile is involved? A channel alone
cannot answer those questions. How Anthill links accounts and grants permission
to manage a profile remains open.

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
profile management or matching. Qualify **client** when referring to software, for
example a web client, mobile client or MCP client.

Keep established library names such as Cats Effect's `IOApp` and http4s's
`HttpApp`. An `HttpApp` is an HTTP request handler. Use `httpApp` for a local
value of that type when a more specific name would add little.

For example, the server can start once and host many conversations. Each conversation
has its own lifecycle. The [logging guide](logging.md#name-an-event) explains
how to make that distinction visible in logs.
