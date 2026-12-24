package agent.anthill.http

import cats.effect.IO
import io.circe.Json
import org.http4s.HttpRoutes
import org.http4s.circe.jsonEncoder
import org.http4s.dsl.io.*

object HealthRoutes:
  private val healthy = Json.obj("status" -> Json.fromString("ok"))

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO]:
    case GET -> Root / "health" => Ok(healthy)
