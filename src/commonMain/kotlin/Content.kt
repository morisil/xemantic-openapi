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

import com.xemantic.json.schema.Schema
import com.xemantic.kotlin.data.api.DataApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * The [Parameter Object](https://spec.openapis.org/oas/v3.2.0.html#parameter-object):
 * a single parameter of an operation, identified by its [name] and [location].
 *
 * A parameter is described either by a [schema], with its [style] of serialization,
 * or by a [content] of a single media type.
 *
 * @property location the `in` field: where the parameter is, one of `query`, `header`, `path`, `cookie`,
 *   or the OpenAPI 3.2 `querystring`.
 * @property example the example value, superseded by [examples] since OpenAPI 3.1.
 */
@Serializable(with = ParameterSerializer::class)
@DataApi
public class Parameter(
    public val name: String,
    public val location: String,
    public val description: String? = null,
    public val required: Boolean? = null,
    public val deprecated: Boolean? = null,
    public val allowEmptyValue: Boolean? = null,
    public val style: String? = null,
    public val explode: Boolean? = null,
    public val allowReserved: Boolean? = null,
    public val schema: Schema? = null,
    public val example: JsonElement? = null,
    public val examples: Map<String, Referenceable<Example>>? = null,
    public val content: Map<String, Referenceable<MediaType>>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
) : Referenceable<Parameter>

/**
 * The [Header Object](https://spec.openapis.org/oas/v3.2.0.html#header-object):
 * a [Parameter] of a header, named by the key of the map holding it.
 */
@Serializable(with = HeaderSerializer::class)
@DataApi
public class Header(
    public val description: String? = null,
    public val required: Boolean? = null,
    public val deprecated: Boolean? = null,
    public val style: String? = null,
    public val explode: Boolean? = null,
    public val schema: Schema? = null,
    public val example: JsonElement? = null,
    public val examples: Map<String, Referenceable<Example>>? = null,
    public val content: Map<String, Referenceable<MediaType>>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
) : Referenceable<Header>

/**
 * The [Request Body Object](https://spec.openapis.org/oas/v3.2.0.html#request-body-object).
 *
 * @property content the content of the request body, by media type, e.g. `application/json`.
 */
@Serializable(with = RequestBodySerializer::class)
@DataApi
public class RequestBody(
    public val description: String? = null,
    public val content: Map<String, Referenceable<MediaType>>? = null,
    public val required: Boolean? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
) : Referenceable<RequestBody>

/**
 * The [Media Type Object](https://spec.openapis.org/oas/v3.2.0.html#media-type-object):
 * the content of a single media type.
 *
 * @property itemSchema the OpenAPI 3.2 schema of each item of a sequential media type, e.g. `text/event-stream`.
 * @property encoding the encoding of the properties of a `multipart` or `application/x-www-form-urlencoded` content.
 * @property prefixEncoding the OpenAPI 3.2 encoding of the leading parts of a positional `multipart` content.
 * @property itemEncoding the OpenAPI 3.2 encoding of the parts of a `multipart` content not covered by [prefixEncoding].
 */
@Serializable(with = MediaTypeSerializer::class)
@DataApi
public class MediaType(
    public val schema: Schema? = null,
    public val itemSchema: Schema? = null,
    public val example: JsonElement? = null,
    public val examples: Map<String, Referenceable<Example>>? = null,
    public val encoding: Map<String, Encoding>? = null,
    public val prefixEncoding: List<Encoding>? = null,
    public val itemEncoding: Encoding? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
) : Referenceable<MediaType>

/**
 * The [Encoding Object](https://spec.openapis.org/oas/v3.2.0.html#encoding-object):
 * the encoding of a single property, or part, of a [MediaType].
 *
 * The [encoding], [prefixEncoding] and [itemEncoding] are the OpenAPI 3.2 encodings of a nested `multipart` content.
 */
@Serializable(with = EncodingSerializer::class)
@DataApi
public class Encoding(
    public val contentType: String? = null,
    public val headers: Map<String, Referenceable<Header>>? = null,
    public val style: String? = null,
    public val explode: Boolean? = null,
    public val allowReserved: Boolean? = null,
    public val encoding: Map<String, Encoding>? = null,
    public val prefixEncoding: List<Encoding>? = null,
    public val itemEncoding: Encoding? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [Example Object](https://spec.openapis.org/oas/v3.2.0.html#example-object).
 *
 * @property dataValue the OpenAPI 3.2 example in its data form, before serialization.
 * @property serializedValue the OpenAPI 3.2 example in its serialized form, as a string.
 * @property value the example, superseded by [dataValue] and [serializedValue] in OpenAPI 3.2.
 * @property externalValue the URI of the example, when it is not embedded.
 */
@Serializable(with = ExampleSerializer::class)
@DataApi
public class Example(
    public val summary: String? = null,
    public val description: String? = null,
    public val dataValue: JsonElement? = null,
    public val serializedValue: String? = null,
    public val value: JsonElement? = null,
    public val externalValue: String? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
) : Referenceable<Example>

/**
 * The [Link Object](https://spec.openapis.org/oas/v3.2.0.html#link-object):
 * an operation which can follow a response, identified by [operationRef] or [operationId].
 *
 * @property parameters the values, or runtime expressions, of the parameters of the linked operation, by name.
 * @property requestBody the value, or runtime expression, of the request body of the linked operation.
 */
@Serializable(with = LinkSerializer::class)
@DataApi
public class Link(
    public val operationRef: String? = null,
    public val operationId: String? = null,
    public val parameters: Map<String, JsonElement>? = null,
    public val requestBody: JsonElement? = null,
    public val description: String? = null,
    public val server: Server? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
) : Referenceable<Link>
