// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1.commands

import com.amesio.sdk.v1.Command

/**
 * Get the authenticated user identity.
 *
 * @see https://amesio.com/business/docs/api/operation/client.v1.users.whoAmI
 *
 * @param headers Request headers including authorization.
 * @param params Path parameters.
 * @param query Query string parameters.
 */
class ClientV1UsersWhoamiCommand(
  override val headers: Map[String, String] = Map.empty,
  override val params: Option[Map[String, String]] = None,
  override val query: Option[Map[String, String]] = None,
) extends Command(
  path = "/v1/auth/whoami",
  method = "get",
  headers = headers,
  params = params,
  query = query,
)
