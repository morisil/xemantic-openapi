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
 * Where OpenAPI allows either an object of type [T], or a [Reference] to one:
 * a JSON object with a `$ref` field is decoded as a [Reference], any other as a [T].
 *
 * Tell them apart with `is`:
 * ```kotlin
 * when (val response = responses.statusCodes?.get("200")) {
 *     is Reference -> println("defined at ${response.ref}")
 *     is Response -> println(response.description)
 *     else -> {}
 * }
 * ```
 *
 * The schemas are not [Referenceable], as a [com.xemantic.json.schema.JsonSchema] has a `$ref` keyword of its own,
 * and neither is a [PathItem], which has its own [PathItem.ref].
 */
public sealed interface Referenceable<out T : Any>

/**
 * The [Reference Object](https://spec.openapis.org/oas/v3.2.0.html#reference-object):
 * a reference to an object defined elsewhere, usually in the [Components] of a document.
 *
 * @property ref the `$ref` field: the URI reference of the object, e.g. `#/components/responses/NotFound`.
 * @property summary the OpenAPI 3.1 summary overriding the one of the referenced object.
 * @property description the OpenAPI 3.1 description overriding the one of the referenced object.
 */
@Serializable(with = ReferenceSerializer::class)
@DataApi
public class Reference(
    public val ref: String,
    public val summary: String? = null,
    public val description: String? = null,
    /**
     * The fields starting with `x-`, which a Reference Object does not allow, but are kept to stay lossless.
     */
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
) : Referenceable<Nothing>
