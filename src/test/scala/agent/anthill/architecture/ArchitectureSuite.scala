package agent.anthill.architecture

import agent.anthill.config.ServerConfig
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import java.time.Instant
import java.util.UUID

class ArchitectureSuite extends munit.FunSuite:
  // Scala CLI compiles production and test classes into separate directories.
  private val production = classOf[ServerConfig].getProtectionDomain.getCodeSource.getLocation
  private val classes = new ClassFileImporter().importUrl(production)

  private val domain = "agent.anthill.domain.."
  private val application = "agent.anthill.application.."
  private val http = "agent.anthill.http.."
  private val persistence = "agent.anthill.persistence.."
  private val inference = "agent.anthill.inference.."

  test("HTTP handlers stay independent of persistence and inference implementations"):
    noClasses()
      .that()
      .resideInAPackage(http)
      .should()
      .dependOnClassesThat()
      .resideInAnyPackage(persistence, inference)
      .check(classes)

  // The domain and application packages appear with their first use case.
  test("domain and application stay independent of adapters and server configuration"):
    noClasses()
      .that()
      .resideInAnyPackage(domain, application)
      .should()
      .dependOnClassesThat()
      .resideInAnyPackage(
        http,
        persistence,
        inference,
        "agent.anthill.config..",
        "org.http4s..",
        "ciris..",
        "java.sql..",
        "javax.sql.."
      )
      .allowEmptyShould(true)
      .check(classes)

  test("domain stays independent of application, Cats Effect and logging"):
    noClasses()
      .that()
      .resideInAPackage(domain)
      .should()
      .dependOnClassesThat()
      .resideInAnyPackage(
        application,
        "cats.effect..",
        "org.typelevel.log4cats..",
        "org.slf4j..",
        "ch.qos.logback.."
      )
      .allowEmptyShould(true)
      .check(classes)

  test("domain receives time and generated IDs as inputs"):
    noClasses()
      .that()
      .resideInAPackage(domain)
      .should()
      .callMethod(classOf[Instant], "now")
      .orShould()
      .callMethod(classOf[System], "currentTimeMillis")
      .orShould()
      .callMethod(classOf[System], "nanoTime")
      .orShould()
      .callMethod(classOf[UUID], "randomUUID")
      .allowEmptyShould(true)
      .check(classes)

  test("application stays independent of concrete Cats Effect IO"):
    noClasses()
      .that()
      .resideInAPackage(application)
      .should()
      .dependOnClassesThat()
      .haveNameMatching("""cats\.effect\.IO(\$.*)?""")
      .allowEmptyShould(true)
      .check(classes)
