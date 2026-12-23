// Copyright (c) Amesio <support@amesio.com>

/*
 * `com.amesio.sdk` is the latest API version: these are the classes of
 * `com.amesio.sdk.v1` under their own names. Import `com.amesio.sdk.v1` to stay on
 * that version when a later one ships.
 */

package com.amesio.sdk

type Command = com.amesio.sdk.v1.Command

type AmesioException = com.amesio.sdk.v1.AmesioException

type Client = com.amesio.sdk.v1.Client
val Client: com.amesio.sdk.v1.Client.type = com.amesio.sdk.v1.Client

type CommandResult = com.amesio.sdk.v1.CommandResult
val CommandResult: com.amesio.sdk.v1.CommandResult.type = com.amesio.sdk.v1.CommandResult

type ValidationException = com.amesio.sdk.v1.ValidationException
val ValidationException: com.amesio.sdk.v1.ValidationException.type = com.amesio.sdk.v1.ValidationException

type UnauthorizedException = com.amesio.sdk.v1.UnauthorizedException
val UnauthorizedException: com.amesio.sdk.v1.UnauthorizedException.type = com.amesio.sdk.v1.UnauthorizedException

type ForbiddenException = com.amesio.sdk.v1.ForbiddenException
val ForbiddenException: com.amesio.sdk.v1.ForbiddenException.type = com.amesio.sdk.v1.ForbiddenException

type NotFoundException = com.amesio.sdk.v1.NotFoundException
val NotFoundException: com.amesio.sdk.v1.NotFoundException.type = com.amesio.sdk.v1.NotFoundException

type ConflictException = com.amesio.sdk.v1.ConflictException
val ConflictException: com.amesio.sdk.v1.ConflictException.type = com.amesio.sdk.v1.ConflictException

type RateLimitException = com.amesio.sdk.v1.RateLimitException
val RateLimitException: com.amesio.sdk.v1.RateLimitException.type = com.amesio.sdk.v1.RateLimitException

type ServerException = com.amesio.sdk.v1.ServerException
val ServerException: com.amesio.sdk.v1.ServerException.type = com.amesio.sdk.v1.ServerException

type UnknownException = com.amesio.sdk.v1.UnknownException
val UnknownException: com.amesio.sdk.v1.UnknownException.type = com.amesio.sdk.v1.UnknownException
