// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1.commands

import com.amesio.sdk.v1.Command

/**
 * Invite a user to an event.
 *
 * @see https://amesio.com/business/docs/api/operation/client.v1.events.createEventInvite
 *
 * @param headers Request headers including authorization.
 * @param params Path parameters.
 * @param query Query string parameters.
 * @param body Request body.
 */
class ClientV1EventsCreateEventInviteCommand(
  override val headers: Map[String, String] = Map.empty,
  override val params: Option[Map[String, String]] = None,
  override val query: Option[Map[String, String]] = None,
  override val body: Option[String] = None,
) extends Command(
  path = "/v1/events/{eventId}/invites",
  method = "post",
  headers = headers,
  params = params,
  query = query,
  body = body,
)
