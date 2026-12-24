package agent.anthill.http

import agent.anthill.http.health.HealthRoutes
import cats.effect.IO
import org.http4s.HttpApp

object ServerRoutes:
  val httpApp: HttpApp[IO] = HealthRoutes.routes.orNotFound
