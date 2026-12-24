# How Anthill works

The [project glossary](glossary.md) defines the terms we use in code, documentation and logs.
See the [Scala 3 code style guide](code-style.md) for when to use significant indentation and braces.
The [logging guide](logging.md) explains how to add structured events and protect user data.

## What the server does today

`GET /health` returns HTTP 200 with the content type `application/json`.
It sends `Cache-Control: no-store` so clients and proxies check the server on each request.

```json
{"status":"ok"}
```

This liveness check confirms that the HTTP server can handle a request. It makes no
promises about external services. Clients that previously compared the body to the
plain text `ok` should now read the JSON `status` field.

Unmatched requests return HTTP 404. There are no provider integrations yet.

## Server startup

[Main](../src/main/scala/agent/anthill/Main.scala) loads
[ServerConfig](../src/main/scala/agent/anthill/config/ServerConfig.scala) once at startup.
Ciris decodes `HTTP_HOST` and `HTTP_PORT` into the ip4s `Host` and `Port` types used by
http4s. Missing values default to `0.0.0.0` and `3000` independently. If either value
fails to decode, startup reports all decoding errors before opening a socket.

Main passes the validated settings to Ember and logs `server.started` once Ember
has bound the HTTP port. On cancellation, Main logs `server.stopping` before
Cats Effect releases the HTTP listener.

## Where a request goes

1. [HealthRoutes](../src/main/scala/agent/anthill/http/HealthRoutes.scala) matches the HTTP method and path.
   For a match, http4s uses its Circe encoder to send the JSON response.
   The route leaves other requests unhandled so future routes can be combined with it.
2. After routing, `orNotFound` turns an unmatched request into a 404 response.
   http4s uses FS2 streams to carry request and response bodies.

The root package `agent.anthill` follows the reverse of the project domain, `anthill.agent`.
The [route tests](../src/test/scala/agent/anthill/http/HealthRoutesSuite.scala) exercise requests
in memory and verify the decoded JSON body. The Docker smoke test checks the
`server.started` event and verifies the HTTP status and media type over a real connection.

## Build and runtime

The [Dockerfile](../Dockerfile) uses Eclipse Temurin 25 on Red Hat Universal Base Image
(UBI) 10 Minimal for both the JDK and JRE. Scala CLI runs on the JDK for formatting,
linting, testing and packaging.
The build uses the directives in [project.scala](../project.scala) to compile the
main sources and package the server, dependencies and resources into one JAR.
The resources include [logback.xml](../src/main/resources/logback.xml).
The runtime uses the corresponding JRE image and runs as UID and GID 10001.
The Make targets drop Linux capabilities, prevent privilege escalation, and use a read-only
root filesystem with temporary storage at `/tmp`.

When updating the toolchain, check current stable releases, refresh the image digests and Scala CLI
artifact checksum, and run `make check security`. The pins make updates deliberate and need periodic review.
