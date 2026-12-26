# Anthill

Anthill will help job seekers find relevant vacancies and recruiting agencies.
Through conversation, the agent will gather information about a candidate's
experience, skills and preferences to suggest matches. Users will be able to
manage their own candidate profile and help friends or relatives manage theirs.

## Architecture and planned channels

The Anthill server is a Scala 3 monolith. The agent will use Cats Effect fibers to
manage concurrent conversations and support multiple inference providers. All
channels will share the same profile management and matching logic.

- [Partners](docs/glossary.md#partners-and-employers) will publish and manage vacancies
  through a single-page web client and a React Native mobile client built with Expo.
- Users will interact with the agent primarily through Telegram and WhatsApp.
- Administrators and partners will have separate HTTP APIs and Model Context Protocol (MCP) endpoints.

See the [architecture guide](docs/architecture.md), [project glossary](docs/glossary.md)
and [HTTP routing plan](docs/http.md).

**Current status.** The server exposes only `GET /health`, which returns HTTP 200
with the JSON body `{"status":"ok"}`. It makes no inference requests and requires no API keys.

## Run locally

Install Docker with BuildKit, GNU Make, and curl. Run the following commands from the repository root.
Docker supplies Java, Scala CLI, and all Scala tooling. The first build downloads the images and dependencies.

```sh
make run
```

Once Ember starts, use a second terminal to query the server.

```sh
make health
# {"status":"ok"}

curl -i http://127.0.0.1:3000/health
```

Docker publishes the server on the host's loopback interface. To change the host port, use
`make run PORT=4000` and `make health PORT=4000`. Press Ctrl+C in the server terminal to stop it.

### Server configuration

All four environment variables are optional. Restart the container to change them.

| Variable | Default | Purpose |
| --- | --- | --- |
| `HTTP_HOST` | `0.0.0.0` | Address or hostname to bind inside the container. |
| `HTTP_PORT` | `3000` | Port to listen on inside the container. |
| `LOG_FORMAT` | `text` | Use `text` locally or `json` for one JSON object per line on stdout. |
| `LOG_LEVEL` | `INFO` | Minimum log level for Anthill and its libraries. |

`make run` passes these settings to Docker and maps the host's `PORT` to `HTTP_PORT`.
For example, `make run PORT=4000 HTTP_PORT=8080` serves requests on port 8080 in
the container. Query it from the host with `make health PORT=4000`.
Keep `HTTP_HOST=0.0.0.0` for Docker port forwarding. Binding to `127.0.0.1` inside
the container limits access to the container itself.

Run `make run LOG_FORMAT=json LOG_LEVEL=INFO` to preview production logging.
See the [logging guide](docs/logging.md) for examples, log levels and privacy rules.

## Development

Run **`make precommit`** before committing. Review the formatted files before staging them.
Use **`make check`** for the same validation without rewriting source files.
Neither command stages files or creates a commit.

[GitHub Actions](.github/workflows/ci.yml) runs `make check` followed by `make security`
on every pull request and push to `main`. A new commit on a pull request cancels its
previous run. Run `make check security` to reproduce both steps locally.

The [daily dependency workflow](.github/workflows/dependencies.yml) checks for
updates and scans the runtime even when the code has not changed. See the
[dependency review guide](docs/dependencies.md) for coverage and merge policy.

| Command | What it does |
| --- | --- |
| `make tools` | Build the Scala CLI development image. |
| `make fmt` | Format Scala code with Scalafmt. |
| `make fmt-check` | Fail if any Scala files need formatting. |
| `make compile` | Compile server and test sources with strict warnings and WartRemover checks. |
| `make lint` | Run `make compile` and check Scalafix rules without rewriting files. |
| `make scalafix` | Apply configured Scalafix rewrites to server and test sources. |
| `make test` | Run MUnit tests, including [ArchUnit checks](docs/architecture.md#automated-checks), and fail if no tests run. |
| `make build` | Package the server and build the `anthill:local` runtime image. |
| `make smoke` | Verify the JSON startup event and HTTP 200 with a JSON media type on `/health` in an isolated container. |
| `make check` or `make` | Check formatting, lint, test, build and smoke-test. |
| `make precommit` | Apply formatting, then run `make check`. |
| `make security` | Scan the packaged image and resolved runtime dependencies with Trivy. |
| `make renovate-check` | Validate Renovate's configuration in Docker without a GitHub token. |

Compiler warnings fail the build. In particular, `-Wnonunit-statement` catches
discarded expressions such as a call returning `IO[Unit]` that was left out of
an effect sequence. WartRemover rejects `Option.get`, `Try.get`, `Thread.sleep`
and `asInstanceOf` in server and test sources.

Scalafix 0.14.10 runs through Scala CLI’s experimental `fix` command in Docker.
The rule list in
[`.scalafix.conf`](.scalafix.conf) is intentionally empty, so `No rules requested to run`
is expected. As we add rules, `make lint`,
`make check`, `make precommit` and CI will check them automatically. Only
`make scalafix` applies Scalafix rewrites.

The security check fails on **High** or **Critical** vulnerabilities with a published fix,
or if a scan fails to run. The first run downloads vulnerability and Java databases
from GitHub Container Registry. Docker caches them in the `anthill-trivy` volume, which
can take several gigabytes. The scan uses a temporary image archive and a read-only
copy of the runtime JARs because packaging them into one JAR hides dependency metadata.

Scala CLI directives live in [project.scala](project.scala). Production and test sources use
matching package paths under `src/main/scala` and `src/test/scala`. The [project documentation](docs/README.md)
explains the HTTP contract, lifecycle and build.

Local Docker options can go in the ignored `Makefile.local`. Use `TOOL_ARGS` for development
containers, `BUILD_ARGS` for the server build, and `TRIVY_ARGS` for the scanner.
Keep credentials out of Make variables and logs.
