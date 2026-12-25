# Logging in Anthill

Anthill uses [log4cats](https://github.com/typelevel/log4cats#logging-using-capabilities)
to express logging as a Cats Effect action. SLF4J sends both server and library
events to Logback, which writes to stdout.

## Run and inspect

`make run` prints readable text at `INFO`. Use the following command to try the
production format locally.

```sh
make run LOG_FORMAT=json LOG_LEVEL=INFO
```

[Logback](../src/main/resources/logback.xml) reads the environment at startup.
Use lowercase `json` for one JSON object per line or `text` for readable output.
`LOG_LEVEL` sets the root threshold, including library logs. Restart the container
after a change. Docker captures stdout, so the server needs no log files.

Look for `mdc.event` in JSON. The startup record includes the port Ember actually
bound inside the container. A typical record contains these fields.

```json
{
  "level": "INFO",
  "loggerName": "agent.anthill.Main",
  "message": "Anthill server started",
  "mdc": { "event": "server.started", "port": "3000" }
}
```

## Name an event

Choose the subject using the [project glossary](glossary.md). Use lowercase,
dot-separated words. End with a past-tense verb for a completed action or a
lifecycle state for a transition in progress. Keep IDs and other variable data
in separate fields so the event name stays stable.

| Event | When to emit it |
| --- | --- |
| `server.started` | Ember has bound the HTTP port. |
| `server.stopping` | The running server has begun shutting down. Resource cleanup may still be in progress. |

Use the most specific subject for future events. For example, `conversation.started`
would describe one conversation, `http.request.completed` one request and
`inference.request.failed` one failed call to a provider.

## Add a log to a component

1. Log at an application or adapter boundary where you know the outcome. Keep
   domain models and pure business rules free of logging.
2. Accept `LoggerFactory[F]` with `using` and obtain a named logger once per
   component. [Main](../src/main/scala/agent/anthill/Main.scala) supplies the
   concrete factory with `Slf4jFactory.create[IO]`. Use log4cats directly and
   keep Logback configuration in the resource file.
3. Give the event a stable name and a short message. Pass searchable values as
   fields. Compose the resulting `F[Unit]` with the operation it describes.

For example, a future worker could record completion after its work succeeds.
Following the [effect strategy](architecture.md#effect-strategy), the worker
needs only `FlatMap[F]` to sequence the two actions and a factory for logging.

```scala
import cats.FlatMap
import cats.syntax.flatMap.*
import org.typelevel.log4cats.LoggerFactory

final class VacancySync[F[_]: FlatMap](using LoggerFactory[F]):
  private val logger = LoggerFactory[F].getLogger

  def run(sync: F[Int]): F[Unit] =
    sync.flatMap: count =>
      logger.info(Map("event" -> "vacancy.sync.completed", "count" -> count.toString))(
        "Vacancy sync completed"
      )
```

An unsequenced logging action never runs. Use `flatMap`, `flatTap` or `*>` to
sequence it. Avoid `unsafeRunSync`, detached fibers and custom logging wrappers.
Pass context on each call. Cats Effect fibers can move between threads, so
manually setting thread-local MDC across an effect can mix unrelated requests.

## Choose a level

| Level | Use it for |
| --- | --- |
| `TRACE` | Fine-grained diagnostics during a targeted investigation. |
| `DEBUG` | Decisions and intermediate results useful for debugging. |
| `INFO` | Lifecycle events and meaningful operation outcomes. |
| `WARN` | Recoverable failures that require attention, such as repeated retries. |
| `ERROR` | Failures that prevent an operation from completing. |

Log a failure once in the component that handles it. Avoid repeated logs as the
same error propagates. Keep routine health probes quiet.

## Protect user data

- Allow only reviewed fields, such as event names, counts, durations and opaque
  operation IDs. Use a fresh correlation ID that carries no personal information.
- Never log credentials, authorization headers, personal information, résumés,
  profile details, conversation content, prompts or model responses. This applies
  at every level.
- Keep raw requests, configuration objects and untrusted strings out of messages
  and fields. Exception messages and stack traces can contain the same data.
  Use a safe error category when a throwable may expose sensitive values.

Run `make check` after changing the setup. The smoke test checks that the packaged
server emits the structured startup event and answers `GET /health`. For a new
event, inspect both formats and check that its fields are safe and appear only
when the operation reaches the intended outcome.
