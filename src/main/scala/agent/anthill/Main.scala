package agent.anthill

import agent.anthill.http.HealthRoutes
import cats.effect.{IO, IOApp}
import com.comcast.ip4s.*
import org.http4s.ember.server.EmberServerBuilder

object Main extends IOApp.Simple:
  def run: IO[Unit] =
    EmberServerBuilder
      .default[IO]
      .withHost(ipv4"0.0.0.0")
      .withPort(port"3000")
      .withHttpApp(HealthRoutes.routes.orNotFound)
      .build
      .useForever
