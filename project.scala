//> using scala 3.10.1
//> using jvm system
//> using resourceDir src/main/resources
//> using options -deprecation -feature -unchecked -Wunused:all -Wvalue-discard -Wnonunit-statement -Werror

//> using plugin org.wartremover:::wartremover:3.6.3
//> using options -P:wartremover:traverser:org.wartremover.warts.OptionPartial
//> using options -P:wartremover:traverser:org.wartremover.warts.TryPartial
//> using options -P:wartremover:traverser:org.wartremover.warts.ThreadSleep
//> using options -P:wartremover:traverser:org.wartremover.warts.AsInstanceOf

//> using dep org.typelevel::cats-effect:3.7.1
//> using dep co.fs2::fs2-core:3.16.0
//> using dep io.circe::circe-core:0.14.17
//> using dep is.cir::ciris-http4s:3.15.2
//> using dep org.http4s::http4s-circe:0.23.39
//> using dep org.http4s::http4s-ember-server:0.23.39
//> using dep org.http4s::http4s-dsl:0.23.39
//> using dep org.typelevel::log4cats-slf4j:2.8.0
//> using dep org.slf4j:slf4j-api:2.0.20
//> using dep ch.qos.logback:logback-classic:1.6.10

//> using test.dep org.typelevel::munit-cats-effect:2.2.1
//> using test.dep com.tngtech.archunit:archunit:1.5.1
