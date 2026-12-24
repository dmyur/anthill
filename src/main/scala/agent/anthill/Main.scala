package agent.anthill

import agent.anthill.config.ServerConfig
import agent.anthill.http.HealthRoutes
import cats.effect.{IO, IOApp}
import org.http4s.ember.server.EmberServerBuilder
import org.typelevel.log4cats.LoggerFactory
import org.typelevel.log4cats.slf4j.Slf4jFactory

object Main extends IOApp.Simple:
  private given LoggerFactory[IO] = Slf4jFactory.create[IO]
  private val logger = LoggerFactory[IO].getLogger

  def run: IO[Unit] =
    ServerConfig.load.flatMap: config =>
      EmberServerBuilder
        .default[IO]
        .withHost(config.host)
        .withPort(config.port)
        .withHttpApp(HealthRoutes.routes.orNotFound)
        .build
        .use: server =>
          val fields = Map("event" -> "server.started", "port" -> server.address.getPort.toString)
          val stopping = logger.info(Map("event" -> "server.stopping"))("Anthill server stopping")
          logger.info(fields)("Anthill server started") *> IO.never[Unit].onCancel(stopping)
