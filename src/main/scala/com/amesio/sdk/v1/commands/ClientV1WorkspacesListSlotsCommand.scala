// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1.commands

import com.amesio.sdk.v1.Command

/**
 * List the times a service can be booked.
 *
 * @see https://amesio.com/business/docs/api/operation/client.v1.workspaces.listWorkspaceSlots
 *
 * @param headers Request headers including authorization.
 * @param params Path parameters.
 * @param query Query string parameters.
 */
class ClientV1WorkspacesListSlotsCommand(
  override val headers: Map[String, String] = Map.empty,
  override val params: Option[Map[String, String]] = None,
  override val query: Option[Map[String, String]] = None,
) extends Command(
  path = "/v1/workspaces/{workspaceId}/slots",
  method = "get",
  headers = headers,
  params = params,
  query = query,
)
