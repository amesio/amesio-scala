// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1.commands

import com.amesio.sdk.v1.Command

/**
 * Read the history of a booking.
 *
 * @see https://amesio.com/business/docs/api/operation/client.v1.workspaces.readBookingTimeline
 *
 * @param headers Request headers including authorization.
 * @param params Path parameters.
 * @param query Query string parameters.
 */
class ClientV1WorkspacesReadBookingTimelineCommand(
  override val headers: Map[String, String] = Map.empty,
  override val params: Option[Map[String, String]] = None,
  override val query: Option[Map[String, String]] = None,
) extends Command(
  path = "/v1/workspaces/{workspaceId}/bookings/{bookingId}/timeline",
  method = "get",
  headers = headers,
  params = params,
  query = query,
)
