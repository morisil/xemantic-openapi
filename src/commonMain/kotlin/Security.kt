/*
 * Copyright 2026 Kazimierz Pogoda / Xemantic
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.xemantic.openapi

import com.xemantic.kotlin.data.api.DataApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * The [Security Scheme Object](https://spec.openapis.org/oas/v3.2.0.html#security-scheme-object).
 *
 * @property type the type of the scheme.
 * @property name the name of the header, query parameter or cookie of an `apiKey`.
 * @property location the `in` field: where the `apiKey` is, one of [ParameterLocation.Query],
 *   [ParameterLocation.Header] or [ParameterLocation.Cookie].
 * @property scheme the HTTP authentication scheme of an `http` scheme, e.g. `bearer` —
 *   a string, as the names of the schemes are case-insensitive, and come from a registry of IANA.
 * @property bearerFormat the format of a `bearer` token, e.g. `JWT`.
 * @property flows the flows of an `oauth2` scheme.
 * @property openIdConnectUrl the discovery URL of an `openIdConnect` scheme.
 * @property oauth2MetadataUrl the OpenAPI 3.2 URL of the OAuth2 authorization server metadata of an `oauth2` scheme.
 * @property deprecated the OpenAPI 3.2 deprecation of the scheme.
 */
@Serializable(with = SecuritySchemeSerializer::class)
@DataApi
public class SecurityScheme(
    public val type: SecuritySchemeType,
    public val description: String? = null,
    public val name: String? = null,
    public val location: ParameterLocation? = null,
    public val scheme: String? = null,
    public val bearerFormat: String? = null,
    public val flows: OAuthFlows? = null,
    public val openIdConnectUrl: String? = null,
    public val oauth2MetadataUrl: String? = null,
    public val deprecated: Boolean? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
) : Referenceable<SecurityScheme>

/**
 * The [OAuth Flows Object](https://spec.openapis.org/oas/v3.2.0.html#oauth-flows-object).
 *
 * @property deviceAuthorization the OpenAPI 3.2 device authorization flow.
 */
@Serializable(with = OAuthFlowsSerializer::class)
@DataApi
public class OAuthFlows(
    public val implicit: OAuthFlow? = null,
    public val password: OAuthFlow? = null,
    public val clientCredentials: OAuthFlow? = null,
    public val authorizationCode: OAuthFlow? = null,
    public val deviceAuthorization: OAuthFlow? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [OAuth Flow Object](https://spec.openapis.org/oas/v3.2.0.html#oauth-flow-object).
 *
 * @property deviceAuthorizationUrl the OpenAPI 3.2 device authorization URL.
 * @property scopes the descriptions of the available scopes, by scope name.
 */
@Serializable(with = OAuthFlowSerializer::class)
@DataApi
public class OAuthFlow(
    public val authorizationUrl: String? = null,
    public val deviceAuthorizationUrl: String? = null,
    public val tokenUrl: String? = null,
    public val refreshUrl: String? = null,
    public val scopes: Map<String, String>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)
