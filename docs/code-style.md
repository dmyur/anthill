# Scala 3 code style

## Significant indentation and braces

**Prefer braceless syntax wherever it reads clearly.** Use two spaces per indentation
level. Keep braces when they make it easier to see which lines belong together or
where a block ends.

After `=`, `=>`, `then`, `else`, or `match`, the reader already expects an expression
or a set of cases. Let indentation show its extent.

```scala
def displayName(name: String): String =
  val trimmed = name.trim
  if trimmed.isEmpty then "Anonymous"
  else trimmed
```

In [HealthRoutes](../src/main/scala/agent/anthill/http/health/HealthRoutes.scala), the colon
after `HttpRoutes.of[IO]` introduces the cases that define the route.

```scala
object HealthRoutes:
  private val healthy = Json.obj("status" -> Json.fromString("ok"))

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO]:
    case GET -> Root / "health" => Ok(healthy, `Cache-Control`(`no-store`))
```

Braces can help distinguish a callback from the code that follows it. For example,
in `responses.map { response => response.status }.distinct`, the closing brace makes
it clear that `distinct` applies to the collection of statuses.

When reviewing a change, ask whether a reader can identify the scope at a glance.
If removing braces makes that harder, keep them. If both forms read equally well,
prefer indentation for new code and leave unrelated code alone.

### Rationale

Martin Odersky [explains why indentation reads naturally after tokens such as `=` and `then`](https://github.com/scala/scala3/issues/7136#issuecomment-536272266).
His [Scala compiler formatting example](https://github.com/scala/scala3/pull/25252/files)
also illustrates how braces and indentation can work together. Anthill applies that
reasoning to each block, with indentation as the default.
