package agent.anthill.http

import cats.effect.IO
import munit.CatsEffectSuite
import org.http4s.{MediaType, Method, Request, Status}
import org.http4s.implicits.*

class HealthRoutesSuite extends CatsEffectSuite:
  private val app = HealthRoutes.routes.orNotFound

  test("GET /health returns 200 with a plain text body") {
    val request = Request[IO](Method.GET, uri"/health")
    for
      response <- app.run(request)
      body <- response.as[String]
    yield
      assertEquals(response.status, Status.Ok)
      assertEquals(response.contentType.map(_.mediaType), Some(MediaType.text.plain))
      assertEquals(body, "ok")
  }

  test("unmatched paths return 404") {
    app.run(Request[IO](Method.GET, uri"/missing")).map { response =>
      assertEquals(response.status, Status.NotFound)
    }
  }

  test("the health route leaves other methods unhandled") {
    HealthRoutes.routes.run(Request[IO](Method.POST, uri"/health")).value.map { result =>
      assert(result.isEmpty)
    }
  }
