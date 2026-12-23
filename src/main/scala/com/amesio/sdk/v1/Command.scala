// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1

import java.net.URI
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.Duration
import scala.util.matching.Regex

/**
 * Result of an API command execution.
 *
 * @param success Whether the request was successful (2xx status code).
 * @param statusCode HTTP status code as a string.
 * @param headers Response headers.
 * @param body Response body as a string.
 */
case class CommandResult(
  success: Boolean,
  statusCode: String,
  headers: Map[String, String],
  body: Option[String]
)

/**
 * Encapsulates an API request with typed input and HTTP transport logic.
 *
 * @param path URL path template.
 * @param method HTTP method.
 * @param headers Request headers including authorization.
 * @param params Path parameters.
 * @param query Query string parameters.
 * @param body Request body.
 */
abstract class Command(
  val path: String,
  val method: String,
  val headers: Map[String, String] = Map.empty,
  val params: Option[Map[String, String]] = None,
  val query: Option[Map[String, String]] = None,
  val body: Option[String] = None
) {

  private val PathParamRe: Regex = """\{([a-zA-Z0-9]+)\}""".r

  /** Replace path parameter placeholders with actual values. */
  private def compilePath(): String = {
    params match {
      case None => path
      case Some(p) =>
        PathParamRe.replaceAllIn(path, m => {
          val key = m.group(1)
          // A value is one path segment: `/`, `?` or `#` in it would otherwise
          // change the route, start the query or cut the URL short. URLEncoder
          // is a form encoder, so its `+` for a space becomes `%20`.
          val value = p.get(key)
            .map(v => URLEncoder.encode(v, StandardCharsets.UTF_8).replace("+", "%20"))
            .getOrElse(m.matched)
          Regex.quoteReplacement(value)
        })
    }
  }

  /**
   * Whether a retry could apply this command twice and the caller has not
   * already named the logical call with an Idempotency-Key.
   */
  private[sdk] def needsIdempotencyKey: Boolean = {
    val upper = method.toUpperCase
    (upper == "POST" || upper == "PATCH") && !headers.keys.exists(_.equalsIgnoreCase("Idempotency-Key"))
  }

  /**
   * Execute the command against the API client.
   *
   * @param client The HttpClient to use for sending the request.
   * @param baseUrl The base URL for the API.
   * @param defaultHeaders Default headers to merge with command headers.
   * @param timeout Bound on the whole request, or None for none.
   * @return A CommandResult with success flag, status code, headers, and body.
   */
  def send(
    client: HttpClient,
    baseUrl: String,
    defaultHeaders: Map[String, String],
    timeout: Option[Duration] = None
  ): CommandResult = {
    val compiledPath = compilePath()

    val queryString = query match {
      case Some(q) if q.nonEmpty =>
        "?" + q.map { case (k, v) =>
          URLEncoder.encode(k, StandardCharsets.UTF_8) + "=" + URLEncoder.encode(v, StandardCharsets.UTF_8)
        }.mkString("&")
      case _ => ""
    }

    val uri = URI.create(s"$baseUrl$compiledPath$queryString")
    // A command header replaces the client's of the same name, in any case:
    // header() adds a value rather than replacing one, so both would go out.
    val clientHeaders = defaultHeaders.filterNot { case (name, _) => headers.keys.exists(_.equalsIgnoreCase(name)) }
    val mergedHeaders = clientHeaders ++ headers

    val bodyPublisher = body match {
      case Some(b) => HttpRequest.BodyPublishers.ofString(b)
      case None => HttpRequest.BodyPublishers.noBody()
    }

    var builder = HttpRequest.newBuilder()
      .uri(uri)
      .method(method.toUpperCase, bodyPublisher)

    for ((key, value) <- mergedHeaders) {
      builder = builder.header(key, value)
    }

    // The client's connectTimeout bounds only the TCP connect; without this a
    // server that accepts and never answers holds the caller forever.
    for (limit <- timeout) {
      builder = builder.timeout(limit)
    }

    if (body.isDefined) {
      builder = builder.header("Content-Type", "application/json")
    }

    val request = builder.build()
    val response = client.send(request, HttpResponse.BodyHandlers.ofString())

    val statusCode = response.statusCode()
    val success = statusCode >= 200 && statusCode < 300

    val responseHeaders = {
      val headers = scala.collection.mutable.Map[String, String]()
      response.headers().map().forEach { (key, values) =>
        if (!values.isEmpty) {
          headers.put(key, values.get(0))
        }
      }
      headers.toMap
    }

    val responseBody = Option(response.body()).filter(_.nonEmpty)

    CommandResult(
      success = success,
      statusCode = statusCode.toString,
      headers = responseHeaders,
      body = responseBody
    )
  }
}
