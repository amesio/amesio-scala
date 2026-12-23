// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1

import java.net.URI
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.time.Duration
import java.util.UUID
import scala.util.matching.Regex

/**
 * HTTP client for communicating with the Amesio API.
 *
 * Every request carries `X-User-Agent`: `amesio-scala/<version>`, behind any `userAgentProducts`,
 * such as `my-crm-sync/2.1.0 amesio-scala/1.2.3`. The SDK never sets `User-Agent`, which stays the
 * JDK's own. A header in `headers` is sent as given, and an `X-User-Agent` there replaces the SDK's.
 * `telemetryDisabled`, or the environment variable `AMESIO_TELEMETRY_DISABLED` set to `1` or `true`,
 * sends no `X-User-Agent`.
 *
 * @param endpoint Base URL for the API.
 * @param apiKey Workspace API key, sent in the `X-API-Key` header.
 * @param headers Default headers to include in every request.
 * @param timeout Request timeout in seconds.
 * @param maxRetries Maximum number of retries for retryable errors.
 * @param retryBaseDelay Base delay in seconds for exponential backoff.
 * @param accessToken OAuth access token of an installed app, sent as `Authorization: Bearer <token>`.
 *   Pass `apiKey` or `accessToken`, not both; an empty string counts as not given.
 * @param userAgentProducts What is built on this SDK, named in front of `amesio-scala/<version>` in the
 *   order given, such as `Seq("my-crm-sync/2.1.0")`. Each entry is one `name/version` product of RFC 9110
 *   token characters, at most 64 characters long; any other entry is ignored, and only the first 8 valid
 *   entries are kept.
 * @param telemetryDisabled Send no `X-User-Agent`, and ignore `userAgentProducts`;
 *   headers in `headers` still go out untouched. Setting the environment variable
 *   `AMESIO_TELEMETRY_DISABLED` to `1` or `true` (any case) has the same effect.
 * @throws IllegalArgumentException When both `apiKey` and `accessToken` are given.
 */
class Client(
  val endpoint: String = "https://api.amesio.com",
  val apiKey: Option[String] = None,
  val headers: Map[String, String] = Map.empty,
  val timeout: Long = 30,
  val maxRetries: Int = 3,
  val retryBaseDelay: Double = 0.5,
  val accessToken: Option[String] = None,
  val userAgentProducts: Seq[String] = Seq.empty,
  val telemetryDisabled: Boolean = false
) {

  // First in the body, so it runs before any header or HTTP client is built. Thrown by
  // hand: require would prefix the message with "requirement failed".
  if (apiKey.exists(_.nonEmpty) && accessToken.exists(_.nonEmpty)) {
    throw new IllegalArgumentException("Pass either apiKey or accessToken to the Amesio client, not both.")
  }

  /** SDK version. */
  val version: String = Client.Version

  private val userAgent: Option[String] =
    if (telemetryDisabled || Client.isTelemetryDisabledByEnvironment) None
    else Some(Client.userAgentWith(userAgentProducts))

  private val defaultHeaders: Map[String, String] = {
    val sdk = userAgent.fold(Map.empty[String, String])(value => Map("X-User-Agent" -> value))
    // The caller's own headers win over the SDK's, in whatever case they are spelled.
    val base = headers.foldLeft(sdk) { case (merged, (name, value)) =>
      merged.filterNot { case (existing, _) => existing.equalsIgnoreCase(name) } + (name -> value)
    }
    val withKey = apiKey.filter(_.nonEmpty).fold(base)(key => base + ("X-API-Key" -> key))

    accessToken.filter(_.nonEmpty).fold(withKey)(token => withKey + ("Authorization" -> s"Bearer $token"))
  }

  private val httpClient: HttpClient = HttpClient.newBuilder()
    .connectTimeout(Duration.ofSeconds(timeout))
    .build()

  private def isRetryable(statusCode: Int): Boolean = {
    statusCode == 429 || statusCode >= 500
  }

  private val EnvelopeField: Regex = "\"(code|message)\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"".r

  /**
   * A one-line message for an error response: the status, then the error
   * envelope's `code` and `message` (`HTTP 404 NotFound: Not found`), or the
   * body itself cut to 200 characters when it carries neither.
   */
  private def summarize(status: Int, body: Option[String]): String = {
    val prefix = s"HTTP $status"
    val text = body.map(_.trim).getOrElse("")

    if (text.isEmpty) return prefix

    // The top-level fields come before `details`, so the first match of each is the envelope's own.
    val fields = EnvelopeField.findAllMatchIn(text).map(m => m.group(1) -> m.group(2)).toList.reverse.toMap
    val code = fields.get("code")
    val message = fields.get("message")

    if (code.isEmpty && message.isEmpty) {
      return s"$prefix: ${if (text.length > 200) text.take(200) + "..." else text}"
    }

    prefix + code.fold("")(c => s" $c") + message.fold("")(m => s": $m")
  }

  private def raiseForStatus(result: CommandResult): Unit = {
    val status = result.statusCode.toInt

    if (status >= 200 && status < 300) return

    val message = summarize(status, result.body)

    status match {
      case 400 => throw ValidationException(message, status, result.body)
      case 401 => throw UnauthorizedException(message, status, result.body)
      case 403 => throw ForbiddenException(message, status, result.body)
      case 404 => throw NotFoundException(message, status, result.body)
      case 409 => throw ConflictException(message, status, result.body)
      case 429 => throw RateLimitException(message, status, result.body)
      case s if s >= 500 => throw ServerException(message, status, result.body)
      case _ => throw UnknownException(message, status, result.body)
    }
  }

  /**
   * The client's headers for one call. A credential given to `send` replaces every
   * credential header the client would send, however it was spelled in `headers`. The
   * maps are immutable, so the client and concurrent calls never see another call's
   * credential.
   */
  private def headersFor(apiKey: Option[String], accessToken: Option[String]): Map[String, String] = {
    val key = apiKey.filter(_.nonEmpty)
    val token = accessToken.filter(_.nonEmpty)

    // Thrown by hand: require would prefix the message with "requirement failed".
    if (key.isDefined && token.isDefined) {
      throw new IllegalArgumentException("Pass either apiKey or accessToken to send, not both.")
    }

    val credential = key.map("X-API-Key" -> _).orElse(token.map(t => "Authorization" -> s"Bearer $t"))

    credential.fold(defaultHeaders) { header =>
      defaultHeaders.filterNot { case (name, _) =>
        name.equalsIgnoreCase("X-API-Key") || name.equalsIgnoreCase("Authorization")
      } + header
    }
  }

  /**
   * Send a command to the API with automatic retries.
   *
   * An `apiKey` or `accessToken` given here authenticates this request, and every retry of
   * it, instead of the client's credential: the client's `X-API-Key` and `Authorization`
   * headers, from its credential or its `headers`, are left out. Headers set on the command
   * still win. The client itself is unchanged.
   *
   * @param command The command instance to execute against the API.
   * @param raiseOnError If true, throws typed exceptions on non-2xx responses.
   * @param apiKey Workspace API key for this request only, sent in the `X-API-Key` header.
   * @param accessToken OAuth access token for this request only, sent as `Authorization: Bearer <token>`.
   * @return A CommandResult with success flag, status code, headers, and body.
   * @throws IllegalArgumentException When both `apiKey` and `accessToken` are given; no request is sent.
   */
  def send(
    command: Command,
    raiseOnError: Boolean = true,
    apiKey: Option[String] = None,
    accessToken: Option[String] = None
  ): CommandResult = {
    var lastResult: CommandResult = null
    val callHeaders = headersFor(apiKey, accessToken)

    // A retried POST that reached the server the first time would create the
    // record twice. One key per logical call, minted before the loop, lets the
    // server recognise every attempt as the same request; it rides on a copy of
    // the defaults so the caller's command is left as it was built.
    val requestHeaders =
      if (command.needsIdempotencyKey) callHeaders + ("Idempotency-Key" -> UUID.randomUUID().toString)
      else callHeaders

    for (attempt <- 0 to maxRetries) {
      val result = command.send(httpClient, endpoint, requestHeaders, Some(Duration.ofSeconds(timeout)))
      lastResult = result

      if (result.success) return result

      val status = result.statusCode.toInt

      if (!isRetryable(status) || attempt == maxRetries) {
        if (raiseOnError) raiseForStatus(lastResult)
        return lastResult
      }

      val delay = (retryBaseDelay * Math.pow(2.0, attempt.toDouble) * 1000).toLong
      Thread.sleep(delay)
    }

    if (raiseOnError && lastResult != null && !lastResult.success) {
      raiseForStatus(lastResult)
    }

    lastResult
  }

  /** Close the underlying HTTP client. */
  def close(): Unit = {
    // HttpClient does not require explicit close in Java 11+
  }
}

object Client {

  /** SDK version. */
  val Version: String = "1.0.8"

  /** The SDK's own product. Each client puts its own products in front of it. */
  private val UserAgent: String = s"amesio-scala/$Version"

  /** One `name/version` product, both halves RFC 9110 token characters. */
  private val UserAgentProduct: Regex = "[!#$%&'*+.^_`|~0-9A-Za-z-]+/[!#$%&'*+.^_`|~0-9A-Za-z-]+".r

  private val MaxUserAgentProducts = 8

  private val MaxUserAgentProductLength = 64

  private def isUserAgentProduct(product: String): Boolean =
    product != null && product.length <= MaxUserAgentProductLength && UserAgentProduct.matches(product)

  // An entry that is not a valid product is dropped rather than thrown on: a library
  // passing an unset version must not break its users' requests.
  private def userAgentWith(products: Seq[String]): String = {
    val kept = Option(products).getOrElse(Seq.empty)
      .filter(isUserAgentProduct)
      .take(MaxUserAgentProducts)

    (kept :+ UserAgent).mkString(" ")
  }

  // A security manager may refuse the read; telemetry then stays as configured.
  private def isTelemetryDisabledByEnvironment: Boolean = {
    val value =
      try Option(System.getenv("AMESIO_TELEMETRY_DISABLED"))
      catch {
        case _: SecurityException => None
      }

    value.map(_.trim.toLowerCase(java.util.Locale.ROOT)).exists(flag => flag == "1" || flag == "true")
  }
}
