
Global / scalaVersion := "3.6.4"
Global / onChangedBuildSource := ReloadOnSourceChanges

import scalajsbundler.sbtplugin.ScalaJSBundlerPlugin.autoImport._
import sbtcrossproject.CrossPlugin.autoImport.{crossProject, CrossType}

// --- 1. SHARED MODULE ---
lazy val models = crossProject(JSPlatform, JVMPlatform)
  .crossType(CrossType.Full)
  .in(file("models"))
  .settings(
    name := "shared",
    scalaVersion := "3.6.4",
    libraryDependencies += "com.lihaoyi" %%% "upickle" % "3.3.1"
  )

lazy val sharedJVM = models.jvm
lazy val sharedJS  = models.js

// --- 2. FRONTEND (Scala.js) ---
lazy val frontend = (project in file("kg-ui"))
  .enablePlugins(ScalaJSBundlerPlugin)
  .dependsOn(sharedJS)
  .settings(
    name := "frontend",
    scalaJSUseMainModuleInitializer := true,
    Compile / npmDependencies ++= Seq(
      "cytoscape" -> "3.28.1",
      "jquery"    -> "3.7.1"
    ),
    libraryDependencies ++= Seq(
      "com.raquo" %%% "laminar"    % "16.0.0",
      "org.scala-js" %%% "scalajs-dom" % "2.8.0"
    ),
    webpackBundlingMode := BundlingMode.LibraryOnly()
  )

// --- 3. BACKEND (Spring Boot) ---
lazy val springBootVersion = "3.2.5"

lazy val kgcore = (project in file("kgcore"))
  .dependsOn(sharedJVM)
  .settings(
    name := "kgcore",
    scalaVersion := "3.6.4",
    libraryDependencies ++= Seq(
      "org.springframework.boot" % "spring-boot-starter-web"      % springBootVersion,
      "org.springframework.boot" % "spring-boot-starter-data-jpa" % springBootVersion,
      "org.neo4j.driver"         % "neo4j-java-driver"            % "6.1.0",
      "org.postgresql"           % "postgresql"                   % "42.7.11",
      "org.springframework.boot" % "spring-boot-starter-test"     % springBootVersion % Test
    )
  )

// --- 4. ROOT WORKSPACE ---
lazy val root = (project in file("."))
  .aggregate(kgcore, frontend, sharedJVM, sharedJS)
  .settings(
    name := "kg-workspace"
  )