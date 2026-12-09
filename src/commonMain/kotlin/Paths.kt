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
 * The [Paths Object](https://spec.openapis.org/oas/v3.2.0.html#paths-object):
 * the [pathItems] by their path, relative to a [Server.url], e.g. `/pets/{petId}`.
 *
 * A field which does not start with `/`, nor with `x-`, is kept in [unknownProperties].
 */
@Serializable(with = PathsSerializer::class)
@DataApi
public class Paths(
    public val pathItems: Map<String, PathItem>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [Path Item Object](https://spec.openapis.org/oas/v3.2.0.html#path-item-object):
 * the operations available on a single path.
 *
 * @property ref the `$ref` field: the URI reference of a path item this one is defined by.
 * @property query the OpenAPI 3.2 `QUERY` operation.
 * @property additionalOperations the OpenAPI 3.2 operations of other HTTP methods, by the method, e.g. `COPY`.
 * @property parameters the parameters of all the operations of this path, unless an operation overrides them.
 */
@Serializable(with = PathItemSerializer::class)
@DataApi
public class PathItem(
    public val ref: String? = null,
    public val summary: String? = null,
    public val description: String? = null,
    public val get: Operation? = null,
    public val put: Operation? = null,
    public val post: Operation? = null,
    public val delete: Operation? = null,
    public val options: Operation? = null,
    public val head: Operation? = null,
    public val patch: Operation? = null,
    public val trace: Operation? = null,
    public val query: Operation? = null,
    public val additionalOperations: Map<String, Operation>? = null,
    public val servers: List<Server>? = null,
    public val parameters: List<Referenceable<Parameter>>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The operations of this path item, by their HTTP method, e.g. `get`,
 * including the [PathItem.additionalOperations], by their method as written, e.g. `COPY`.
 */
public val PathItem.operations: Map<String, Operation>
    get() {
        val item = this
        return buildMap {
            item.get?.let { put("get", it) }
            item.put?.let { put("put", it) }
            item.post?.let { put("post", it) }
            item.delete?.let { put("delete", it) }
            item.options?.let { put("options", it) }
            item.head?.let { put("head", it) }
            item.patch?.let { put("patch", it) }
            item.trace?.let { put("trace", it) }
            item.query?.let { put("query", it) }
            item.additionalOperations?.let { putAll(it) }
        }
    }

/**
 * The [Operation Object](https://spec.openapis.org/oas/v3.2.0.html#operation-object):
 * a single API operation on a path.
 *
 * @property operationId the unique identifier of the operation among all the operations of the document.
 * @property security the security requirements of this operation, overriding [OpenApi.security];
 *   an empty list removes them.
 */
@Serializable(with = OperationSerializer::class)
@DataApi
public class Operation(
    public val tags: List<String>? = null,
    public val summary: String? = null,
    public val description: String? = null,
    public val externalDocs: ExternalDocumentation? = null,
    public val operationId: String? = null,
    public val parameters: List<Referenceable<Parameter>>? = null,
    public val requestBody: Referenceable<RequestBody>? = null,
    public val responses: Responses? = null,
    public val callbacks: Map<String, Referenceable<Callback>>? = null,
    public val deprecated: Boolean? = null,
    public val security: List<SecurityRequirement>? = null,
    public val servers: List<Server>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [Responses Object](https://spec.openapis.org/oas/v3.2.0.html#responses-object):
 * the responses of an operation.
 *
 * A field which is not `default`, a status code, nor starts with `x-`, is kept in [unknownProperties].
 *
 * @property default the response of the status codes not covered by the [statusCodes].
 * @property statusCodes the responses by HTTP status code, e.g. `200`, or by a range of them, e.g. `4XX`.
 */
@Serializable(with = ResponsesSerializer::class)
@DataApi
public class Responses(
    public val default: Referenceable<Response>? = null,
    public val statusCodes: Map<String, Referenceable<Response>>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [Response Object](https://spec.openapis.org/oas/v3.2.0.html#response-object).
 *
 * @property summary the OpenAPI 3.2 short summary of the response.
 * @property description the description of the response, required before OpenAPI 3.2.
 * @property headers the headers of the response, by name.
 * @property content the content of the response, by media type, e.g. `application/json`.
 */
@Serializable(with = ResponseSerializer::class)
@DataApi
public class Response(
    public val summary: String? = null,
    public val description: String? = null,
    public val headers: Map<String, Referenceable<Header>>? = null,
    public val content: Map<String, Referenceable<MediaType>>? = null,
    public val links: Map<String, Referenceable<Link>>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
) : Referenceable<Response>

/**
 * The [Callback Object](https://spec.openapis.org/oas/v3.2.0.html#callback-object):
 * the requests the API may send to the consumer, by a runtime expression of their URL,
 * e.g. `{$request.body#/callbackUrl}`.
 */
@Serializable(with = CallbackSerializer::class)
@DataApi
public class Callback(
    public val pathItems: Map<String, PathItem>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
) : Referenceable<Callback>
