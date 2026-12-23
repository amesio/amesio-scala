// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1.commands

import com.amesio.sdk.v1.Command

/**
 * Write a staff member's time off under the app's own reference.
 *
 * @see https://amesio.com/business/docs/api/operation/client.v1.staff.upsertStaffTimeOff
 *
 * @param headers Request headers including authorization.
 * @param params Path parameters.
 * @param query Query string parameters.
 * @param body Request body.
 */
class ClientV1StaffUpsertTimeOffCommand(
  override val headers: Map[String, String] = Map.empty,
  override val params: Option[Map[String, String]] = None,
  override val query: Option[Map[String, String]] = None,
  override val body: Option[String] = None,
) extends Command(
  path = "/v1/workspaces/{workspaceId}/staff/{memberId}/time-off/{externalRef}",
  method = "put",
  headers = headers,
  params = params,
  query = query,
  body = body,
)
