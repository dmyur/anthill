package agent.anthill.config

import cats.effect.IO
import cats.syntax.all.*
import ciris.{ConfigValue, Effect, env}
import ciris.http4s.*
import com.comcast.ip4s.*

final case class ServerConfig(host: Host, port: Port)

object ServerConfig:
  def load: IO[ServerConfig] = loadFrom(env)

  private[config] def loadFrom(read: String => ConfigValue[Effect, String]): IO[ServerConfig] =
    (
      read("HTTP_HOST").as[Host].default(ipv4"0.0.0.0"),
      read("HTTP_PORT").as[Port].default(port"3000")
    ).parMapN(ServerConfig.apply).load[IO]
