//resolvers += "sbt-plugin-releases" at "https://repo.scala-sbt.org/scalasbt/sbt-plugin-releases/"

// Scala.js core plugin
addSbtPlugin("org.scala-js" % "sbt-scalajs" % "1.21.0")

// Scala.js bundler (provides `webpack` task used in build.sbt)
addSbtPlugin("ch.epfl.scala" % "sbt-scalajs-bundler" % "0.21.1")

// Cross / converter / other project plugins you previously used
addSbtPlugin("org.portable-scala" % "sbt-scalajs-crossproject" % "1.3.2")
addSbtPlugin("org.scalablytyped.converter" % "sbt-converter" % "1.0.0-beta45")

addSbtPlugin("com.github.sbt" % "sbt-native-packager" % "1.10.0")

// FIX: Force the 2.12 binary version explicitly for the plugin engine
dependencyOverrides += "org.scala-lang.modules" % "scala-parser-combinators_2.12" % "2.4.0"