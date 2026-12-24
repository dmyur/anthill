package agent.anthill.http.health

import cats.effect.IO
import io.circe.Json
import org.http4s.CacheDirective.`no-store`
import org.http4s.HttpRoutes
import org.http4s.circe.jsonEncoder
import org.http4s.dsl.io.*
import org.http4s.headers.`Cache-Control`

object HealthRoutes:
  private val healthy = Json.obj("status" -> Json.fromString("ok"))

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO]:
    case GET -> Root / "health" => Ok(healthy, `Cache-Control`(`no-store`))
