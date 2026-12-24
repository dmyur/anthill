package agent.anthill

import agent.anthill.config.ServerConfig
import agent.anthill.http.HealthRoutes
import cats.effect.{IO, IOApp}
import org.http4s.ember.server.EmberServerBuilder

object Main extends IOApp.Simple:
  def run: IO[Unit] =
    ServerConfig.load.flatMap: config =>
      EmberServerBuilder
        .default[IO]
        .withHost(config.host)
        .withPort(config.port)
        .withHttpApp(HealthRoutes.routes.orNotFound)
        .build
        .useForever
