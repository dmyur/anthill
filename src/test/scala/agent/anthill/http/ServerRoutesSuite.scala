package agent.anthill.http

import cats.effect.IO
import munit.CatsEffectSuite
import org.http4s.{Method, Request, Status}
import org.http4s.implicits.*

class ServerRoutesSuite extends CatsEffectSuite:
  test("the server exposes GET /health"):
    ServerRoutes.httpApp
      .run(Request[IO](Method.GET, uri"/health"))
      .map: response =>
        assertEquals(response.status, Status.Ok)

  test("unmatched paths return 404"):
    ServerRoutes.httpApp
      .run(Request[IO](Method.GET, uri"/missing"))
      .map: response =>
        assertEquals(response.status, Status.NotFound)
