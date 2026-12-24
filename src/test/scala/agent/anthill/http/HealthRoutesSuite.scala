package agent.anthill.http

import cats.effect.IO
import io.circe.Json
import munit.CatsEffectSuite
import org.http4s.CacheDirective.`no-store`
import org.http4s.{MediaType, Method, Request, Status}
import org.http4s.circe.jsonDecoder
import org.http4s.headers.`Cache-Control`
import org.http4s.implicits.*

class HealthRoutesSuite extends CatsEffectSuite:
  private val httpApp = HealthRoutes.routes.orNotFound

  test("GET /health returns 200 with a JSON status of ok") {
    val request = Request[IO](Method.GET, uri"/health")
    for
      response <- httpApp.run(request)
      body <- response.as[Json]
    yield
      assertEquals(response.status, Status.Ok)
      assertEquals(response.contentType.map(_.mediaType), Some(MediaType.application.json))
      assertEquals(body, Json.obj("status" -> Json.fromString("ok")))
  }

  test("GET /health tells caches not to store the response") {
    httpApp.run(Request[IO](Method.GET, uri"/health")).map { response =>
      assertEquals(response.headers.get[`Cache-Control`], Some(`Cache-Control`(`no-store`)))
    }
  }

  test("unmatched paths return 404") {
    httpApp.run(Request[IO](Method.GET, uri"/missing")).map { response =>
      assertEquals(response.status, Status.NotFound)
    }
  }

  test("the health route leaves other methods unhandled") {
    HealthRoutes.routes.run(Request[IO](Method.POST, uri"/health")).value.map { result =>
      assert(result.isEmpty)
    }
  }
