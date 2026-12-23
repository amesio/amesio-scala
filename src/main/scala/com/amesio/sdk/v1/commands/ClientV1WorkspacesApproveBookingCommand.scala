// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1.commands

import com.amesio.sdk.v1.Command

/**
 * Approve a workspace booking.
 *
 * @see https://amesio.com/business/docs/api/operation/client.v1.workspaces.approveBooking
 *
 * @param headers Request headers including authorization.
 * @param params Path parameters.
 * @param query Query string parameters.
 * @param body Request body.
 */
class ClientV1WorkspacesApproveBookingCommand(
  override val headers: Map[String, String] = Map.empty,
  override val params: Option[Map[String, String]] = None,
  override val query: Option[Map[String, String]] = None,
  override val body: Option[String] = None,
) extends Command(
  path = "/v1/workspaces/{workspaceId}/bookings/{bookingId}/approve",
  method = "post",
  headers = headers,
  params = params,
  query = query,
  body = body,
)
