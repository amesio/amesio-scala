// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1

/**
 * Base exception for all Amesio API errors.
 *
 * @param message Human-readable error message.
 * @param statusCode HTTP status code.
 * @param body Raw response body.
 */
sealed trait AmesioException extends RuntimeException {
  def message: String
  def statusCode: Int
  def body: Any
  override def getMessage: String = message
}

/** Raised when the request input is invalid (400). */
case class ValidationException(
  message: String = "",
  statusCode: Int = 400,
  body: Any = null
) extends RuntimeException(message) with AmesioException

/** Raised when authentication fails (401). */
case class UnauthorizedException(
  message: String = "",
  statusCode: Int = 401,
  body: Any = null
) extends RuntimeException(message) with AmesioException

/** Raised when the user lacks permission (403). */
case class ForbiddenException(
  message: String = "",
  statusCode: Int = 403,
  body: Any = null
) extends RuntimeException(message) with AmesioException

/** Raised when the resource is not found (404). */
case class NotFoundException(
  message: String = "",
  statusCode: Int = 404,
  body: Any = null
) extends RuntimeException(message) with AmesioException

/** Raised when a resource conflict occurs (409). */
case class ConflictException(
  message: String = "",
  statusCode: Int = 409,
  body: Any = null
) extends RuntimeException(message) with AmesioException

/** Raised when the rate limit is exceeded (429). */
case class RateLimitException(
  message: String = "",
  statusCode: Int = 429,
  body: Any = null
) extends RuntimeException(message) with AmesioException

/** Raised when the server encounters an error (5xx). */
case class ServerException(
  message: String = "",
  statusCode: Int = 500,
  body: Any = null
) extends RuntimeException(message) with AmesioException

/** Raised for any other API error. */
case class UnknownException(
  message: String = "",
  statusCode: Int = 0,
  body: Any = null
) extends RuntimeException(message) with AmesioException
