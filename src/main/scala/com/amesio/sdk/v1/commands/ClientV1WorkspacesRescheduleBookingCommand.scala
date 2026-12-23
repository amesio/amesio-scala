// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1.commands

import com.amesio.sdk.v1.Command

/**
 * Move a booking to a new range.
 *
 * @see https://amesio.com/business/docs/api/operation/client.v1.workspaces.rescheduleBooking
 *
 * @param headers Request headers including authorization.
 * @param params Path parameters.
 * @param query Query string parameters.
 * @param body Request body.
 */
class ClientV1WorkspacesRescheduleBookingCommand(
  override val headers: Map[String, String] = Map.empty,
  override val params: Option[Map[String, String]] = None,
  override val query: Option[Map[String, String]] = None,
  override val body: Option[String] = None,
) extends Command(
  path = "/v1/workspaces/{workspaceId}/bookings/{bookingId}/reschedule",
  method = "post",
  headers = headers,
  params = params,
  query = query,
  body = body,
)
