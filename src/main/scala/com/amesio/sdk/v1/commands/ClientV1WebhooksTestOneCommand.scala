// Copyright (c) Amesio <support@amesio.com>

package com.amesio.sdk.v1.commands

import com.amesio.sdk.v1.Command

/**
 * Send a test delivery to a webhook subscription.
 *
 * @see https://amesio.com/business/docs/api/operation/client.v1.webhooks.testWebhookSubscription
 *
 * @param headers Request headers including authorization.
 * @param params Path parameters.
 * @param query Query string parameters.
 */
class ClientV1WebhooksTestOneCommand(
  override val headers: Map[String, String] = Map.empty,
  override val params: Option[Map[String, String]] = None,
  override val query: Option[Map[String, String]] = None,
) extends Command(
  path = "/v1/integrations/webhooks/{webhookId}/test",
  method = "post",
  headers = headers,
  params = params,
  query = query,
)
