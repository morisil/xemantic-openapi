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
 * An [OpenAPI](https://spec.openapis.org/oas/v3.2.0.html#openapi-object) document:
 * the description of an HTTP API.
 *
 * The model reads the OpenAPI versions 3.0, 3.1 and 3.2:
 * every object declares the fields of all of them,
 * and the KDoc of a field tells the version which introduced it, when it is not 3.0.
 * The [schemas][Components.schemas] are the [Schema]s of xemantic-json-schema.
 *
 * Decoding is lenient and lossless, the same way as the one of a [com.xemantic.json.schema.JsonSchema]:
 * - a field starting with `x-` is kept in the `extensions` of its object,
 * - any other field which is not declared, or whose value does not fit the declared type,
 *   is kept in the `unknownProperties` of its object,
 *
 * so a decoded document is encoded into an equal JSON object.
 * Use [diagnostics] to find the fields which ended up in `unknownProperties`.
 *
 * Only the [openapi] version is required: without it a JSON object is not an OpenAPI document,
 * e.g. it is a Swagger 2.0 one.
 * The other fields the specification requires are required by their objects,
 * so that an object missing one of them is kept in the `unknownProperties` of its parent,
 * and reported by [diagnostics].
 *
 * @property openapi the version of the OpenAPI specification the document uses, e.g. `3.1.0`.
 * @property self the OpenAPI 3.2 `$self` field: the URI of this document, the base URI of its relative references.
 * @property jsonSchemaDialect the OpenAPI 3.1 default `$schema` of the [Schema]s of this document.
 * @property webhooks the OpenAPI 3.1 incoming requests the API consumer may receive, by name.
 * @property security the security requirements of all the operations, unless an operation overrides them.
 */
@Serializable(with = OpenApiSerializer::class)
@DataApi
public class OpenApi(
    public val openapi: String,
    public val self: String? = null,
    public val info: Info? = null,
    public val jsonSchemaDialect: String? = null,
    public val servers: List<Server>? = null,
    public val paths: Paths? = null,
    public val webhooks: Map<String, PathItem>? = null,
    public val components: Components? = null,
    public val security: List<SecurityRequirement>? = null,
    public val tags: List<Tag>? = null,
    public val externalDocs: ExternalDocumentation? = null,
    /**
     * The specification extensions: the fields starting with `x-`.
     */
    public val extensions: Map<String, JsonElement>? = null,
    /**
     * The fields not declared by this class, or whose values do not fit their declared types.
     */
    public val unknownProperties: Map<String, JsonElement>? = null
) {

    /**
     * Renders this document as pretty-printed JSON.
     */
    override fun toString(): String = toJsonString()

}

/**
 * A [Security Requirement Object](https://spec.openapis.org/oas/v3.2.0.html#security-requirement-object):
 * the scopes, or roles, required of each security scheme, by the name of the scheme in [Components.securitySchemes].
 *
 * All the schemes of one requirement apply together,
 * while the requirements of a list are alternatives.
 * An empty requirement makes security optional.
 */
public typealias SecurityRequirement = Map<String, List<String>>

/**
 * The [Info Object](https://spec.openapis.org/oas/v3.2.0.html#info-object): the metadata of the API.
 *
 * @property summary the OpenAPI 3.1 short summary of the API.
 * @property version the version of the API, not of the OpenAPI specification.
 */
@Serializable(with = InfoSerializer::class)
@DataApi
public class Info(
    public val title: String,
    public val version: String,
    public val summary: String? = null,
    public val description: String? = null,
    public val termsOfService: String? = null,
    public val contact: Contact? = null,
    public val license: License? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [Contact Object](https://spec.openapis.org/oas/v3.2.0.html#contact-object).
 */
@Serializable(with = ContactSerializer::class)
@DataApi
public class Contact(
    public val name: String? = null,
    public val url: String? = null,
    public val email: String? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [License Object](https://spec.openapis.org/oas/v3.2.0.html#license-object).
 *
 * @property identifier the OpenAPI 3.1 [SPDX](https://spdx.org/licenses/) license expression, e.g. `Apache-2.0`.
 */
@Serializable(with = LicenseSerializer::class)
@DataApi
public class License(
    public val name: String,
    public val identifier: String? = null,
    public val url: String? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [Server Object](https://spec.openapis.org/oas/v3.2.0.html#server-object).
 *
 * @property url the URL of the server, possibly relative to the document,
 *   and possibly with `{variables}` substituted by the [variables].
 * @property name the OpenAPI 3.2 unique name of the server.
 */
@Serializable(with = ServerSerializer::class)
@DataApi
public class Server(
    public val url: String,
    public val description: String? = null,
    public val name: String? = null,
    public val variables: Map<String, ServerVariable>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [Server Variable Object](https://spec.openapis.org/oas/v3.2.0.html#server-variable-object).
 */
@Serializable(with = ServerVariableSerializer::class)
@DataApi
public class ServerVariable(
    public val default: String,
    public val enum: List<String>? = null,
    public val description: String? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [Components Object](https://spec.openapis.org/oas/v3.2.0.html#components-object):
 * the objects defined for reuse, by name, which are referenced by `#/components/<field>/<name>`.
 *
 * @property pathItems the OpenAPI 3.1 reusable path items.
 * @property mediaTypes the OpenAPI 3.2 reusable media types.
 */
@Serializable(with = ComponentsSerializer::class)
@DataApi
public class Components(
    public val schemas: Map<String, Schema>? = null,
    public val responses: Map<String, Referenceable<Response>>? = null,
    public val parameters: Map<String, Referenceable<Parameter>>? = null,
    public val examples: Map<String, Referenceable<Example>>? = null,
    public val requestBodies: Map<String, Referenceable<RequestBody>>? = null,
    public val headers: Map<String, Referenceable<Header>>? = null,
    public val securitySchemes: Map<String, Referenceable<SecurityScheme>>? = null,
    public val links: Map<String, Referenceable<Link>>? = null,
    public val callbacks: Map<String, Referenceable<Callback>>? = null,
    public val pathItems: Map<String, PathItem>? = null,
    public val mediaTypes: Map<String, Referenceable<MediaType>>? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The [Tag Object](https://spec.openapis.org/oas/v3.2.0.html#tag-object): the metadata of a tag of [Operation.tags].
 *
 * @property summary the OpenAPI 3.2 short summary of the tag.
 * @property parent the OpenAPI 3.2 name of the tag this one is nested in.
 * @property kind the OpenAPI 3.2 kind of the tag, e.g. `nav`, `badge` or `audience`.
 */
@Serializable(with = TagSerializer::class)
@DataApi
public class Tag(
    public val name: String,
    public val summary: String? = null,
    public val description: String? = null,
    public val externalDocs: ExternalDocumentation? = null,
    public val parent: String? = null,
    public val kind: String? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)
