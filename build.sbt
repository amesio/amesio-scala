name := "amesio-sdk"

version := "1.0.8"

scalaVersion := "3.3.1"

organization := "com.amesio"

homepage := Some(url("https://amesio.com/business/docs/sdks/scala"))

licenses := Seq("Apache-2.0" -> url("https://www.apache.org/licenses/LICENSE-2.0"))

scmInfo := Some(ScmInfo(
  url("https://github.com/amesio/amesio-scala"),
  "scm:git:https://github.com/amesio/amesio-scala.git",
  Some("scm:git:ssh://git@github.com/amesio/amesio-scala.git")
))

developers := List(
  Developer("amesio", "Amesio", "support+open-source@amesio.com", url("https://amesio.com"))
)

libraryDependencies ++= Seq(
  "org.scalatest" %% "scalatest" % "3.2.17" % Test
)

// Maven Central through the Central Portal (sbt 1.11 and later): `publishSigned`
// stages the signed artifacts locally, `sonaRelease` uploads and releases them.
publishMavenStyle := true

pomIncludeRepository := { _ => false }

publishTo := localStaging.value

credentials ++= (for {
  username <- sys.env.get("SONATYPE_USERNAME")
  password <- sys.env.get("SONATYPE_PASSWORD")
} yield Credentials("Sonatype Central", "central.sonatype.com", username, password)).toSeq

// The signing key, when the release names one; otherwise gpg's default key.
pgpSigningKey := sys.env.get("PGP_KEY_ID")
