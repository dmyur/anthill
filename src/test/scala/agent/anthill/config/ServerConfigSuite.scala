package agent.anthill.config

import cats.effect.IO
import ciris.{ConfigKey, ConfigValue}
import com.comcast.ip4s.*
import munit.CatsEffectSuite

class ServerConfigSuite extends CatsEffectSuite:
  private def load(variables: (String, String)*): IO[ServerConfig] =
    val values = variables.toMap
    ServerConfig.loadFrom: name =>
      val key = ConfigKey.env(name)
      values.get(name) match
        case Some(value) => ConfigValue.loaded(key, value)
        case None        => ConfigValue.missing(key)

  test("missing variables preserve the default Docker listener"):
    assertIO(load(), ServerConfig(ipv4"0.0.0.0", port"3000"))

  test("the host and port can be overridden independently"):
    for
      host <- load("HTTP_HOST" -> "127.0.0.1")
      port <- load("HTTP_PORT" -> "8080")
    yield
      assertEquals(host, ServerConfig(ipv4"127.0.0.1", port"3000"))
      assertEquals(port, ServerConfig(ipv4"0.0.0.0", port"8080"))

  test("invalid settings fail together instead of falling back to defaults"):
    load("HTTP_HOST" -> "bad host", "HTTP_PORT" -> "65536").attempt.map:
      case Left(error) =>
        assert(error.getMessage.contains("HTTP_HOST"))
        assert(error.getMessage.contains("HTTP_PORT"))
      case Right(config) => fail(s"Expected configuration errors, got $config")
