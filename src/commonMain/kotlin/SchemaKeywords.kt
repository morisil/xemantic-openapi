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
@file:OptIn(InternalJsonSchemaApi::class)

package com.xemantic.openapi

import com.xemantic.json.schema.InternalJsonSchemaApi
import com.xemantic.json.schema.JsonSchema
import com.xemantic.json.schema.JsonSchemaBuilder
import com.xemantic.json.schema.JsonValueSerializer
import com.xemantic.json.schema.ObjectCodec
import com.xemantic.json.schema.SchemaDiagnostic
import com.xemantic.json.schema.SchemaKeyword
import com.xemantic.json.schema.StrictBooleanSerializer
import com.xemantic.json.schema.get
import com.xemantic.json.schema.set
import com.xemantic.json.schema.unknownPropertyDiagnostics
import com.xemantic.kotlin.data.api.DataApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/*
 * The keywords OpenAPI adds to JSON Schema in its Schema Object.
 * A JsonSchema declares only the keywords of JSON Schema, and keeps the other ones in its `unknownProperties`,
 * so each of them is declared here as a SchemaKeyword, reading its value from there,
 * and is exposed as an extension property of a JsonSchema and of its builder.
 */

/**
 * The OpenAPI [Discriminator Object](https://spec.openapis.org/oas/v3.1.1.html#discriminator-object):
 * the name of the property telling apart the alternatives of a `oneOf` or `anyOf`.
 *
 * It keeps the keywords starting with `x-` in [extensions],
 * and other undeclared or invalid ones in [unknownProperties].
 */
@Serializable(with = DiscriminatorSerializer::class)
@DataApi
public class Discriminator(

    /**
     * The name of the property holding the discriminating value.
     */
    public val propertyName: String,

    /**
     * The schema references, or names, by the values of the discriminating property.
     */
    public val mapping: Map<String, String>? = null,

    /**
     * The OpenAPI 3.2 `defaultMapping`: the schema of the instances whose value is not in the [mapping].
     */
    public val defaultMapping: String? = null,

    public val extensions: Map<String, JsonElement>? = null,

    public val unknownProperties: Map<String, JsonElement>? = null

)

/**
 * The OpenAPI [XML Object](https://spec.openapis.org/oas/v3.1.1.html#xml-object):
 * how a schema is represented in XML.
 */
@Serializable(with = XmlSerializer::class)
@DataApi
public class Xml(
    public val name: String? = null,
    public val namespace: String? = null,
    public val prefix: String? = null,
    public val attribute: Boolean? = null,
    public val wrapped: Boolean? = null,
    /**
     * The OpenAPI 3.2 `nodeType`.
     */
    public val nodeType: String? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * The OpenAPI [External Documentation Object](https://spec.openapis.org/oas/v3.1.1.html#external-documentation-object).
 */
@Serializable(with = ExternalDocumentationSerializer::class)
@DataApi
public class ExternalDocumentation(
    public val url: String,
    public val description: String? = null,
    public val extensions: Map<String, JsonElement>? = null,
    public val unknownProperties: Map<String, JsonElement>? = null
)

/**
 * A keyword whose value is an object read by a [codec], reporting the unknown properties of this object.
 */
private class ObjectKeyword<V : Any>(
    override val name: String,
    override val serializer: KSerializer<V>,
    private val codec: () -> ObjectCodec<V, *>,
    private val unknownProperties: (V) -> Map<String, JsonElement>?
) : SchemaKeyword<V> {

    override fun diagnostics(
        value: V,
        pointer: String
    ): List<SchemaDiagnostic> = unknownPropertyDiagnostics(unknownProperties(value), codec(), pointer)

    override fun toString(): String = name

}

/**
 * The OpenAPI `discriminator` keyword of a schema.
 */
public val DiscriminatorKeyword: SchemaKeyword<Discriminator> = ObjectKeyword(
    "discriminator", DiscriminatorSerializer, { DiscriminatorSerializer.codec }, Discriminator::unknownProperties
)

/**
 * The OpenAPI `xml` keyword of a schema.
 */
public val XmlKeyword: SchemaKeyword<Xml> = ObjectKeyword(
    "xml", XmlSerializer, { XmlSerializer.codec }, Xml::unknownProperties
)

/**
 * The OpenAPI `externalDocs` keyword of a schema.
 */
public val ExternalDocsKeyword: SchemaKeyword<ExternalDocumentation> = ObjectKeyword(
    "externalDocs",
    ExternalDocumentationSerializer,
    { ExternalDocumentationSerializer.codec },
    ExternalDocumentation::unknownProperties
)

/**
 * The OpenAPI 3.0 `nullable` keyword of a schema.
 */
public val NullableKeyword: SchemaKeyword<Boolean> = SchemaKeyword("nullable", StrictBooleanSerializer)

/**
 * The OpenAPI 3.0 `example` keyword of a schema.
 */
public val ExampleKeyword: SchemaKeyword<JsonElement> = SchemaKeyword("example", JsonValueSerializer)

/**
 * The keywords OpenAPI adds to JSON Schema, to be passed to the
 * [diagnostics][com.xemantic.json.schema.diagnostics] of a schema, so that they are not reported as unknown.
 *
 * The [diagnostics] of an [OpenApi] document already take them into account.
 */
public val OpenApiVocabulary: List<SchemaKeyword<*>> = listOf(
    DiscriminatorKeyword,
    XmlKeyword,
    ExternalDocsKeyword,
    NullableKeyword,
    ExampleKeyword
)

/**
 * The OpenAPI `discriminator` keyword, or `null` if it is absent or invalid.
 */
public val JsonSchema.discriminator: Discriminator? get() = this[DiscriminatorKeyword]

/**
 * The OpenAPI `xml` keyword, or `null` if it is absent or invalid.
 */
public val JsonSchema.xml: Xml? get() = this[XmlKeyword]

/**
 * The OpenAPI `externalDocs` keyword, or `null` if it is absent or invalid.
 */
public val JsonSchema.externalDocs: ExternalDocumentation? get() = this[ExternalDocsKeyword]

/**
 * The OpenAPI 3.0 `nullable` keyword, replaced by the `null` type in OpenAPI 3.1,
 * or `null` if it is absent or invalid.
 */
public val JsonSchema.nullable: Boolean? get() = this[NullableKeyword]

/**
 * The OpenAPI 3.0 `example` keyword, deprecated in favor of `examples` in OpenAPI 3.1,
 * or `null` if it is absent.
 */
public val JsonSchema.example: JsonElement? get() = this[ExampleKeyword]

/**
 * The OpenAPI `discriminator` keyword of the schema under construction.
 */
public var JsonSchemaBuilder.discriminator: Discriminator?
    get() = this[DiscriminatorKeyword]
    set(value) { this[DiscriminatorKeyword] = value }

/**
 * The OpenAPI `xml` keyword of the schema under construction.
 */
public var JsonSchemaBuilder.xml: Xml?
    get() = this[XmlKeyword]
    set(value) { this[XmlKeyword] = value }

/**
 * The OpenAPI `externalDocs` keyword of the schema under construction.
 */
public var JsonSchemaBuilder.externalDocs: ExternalDocumentation?
    get() = this[ExternalDocsKeyword]
    set(value) { this[ExternalDocsKeyword] = value }

/**
 * The OpenAPI 3.0 `nullable` keyword of the schema under construction.
 */
public var JsonSchemaBuilder.nullable: Boolean?
    get() = this[NullableKeyword]
    set(value) { this[NullableKeyword] = value }

/**
 * The OpenAPI 3.0 `example` keyword of the schema under construction.
 */
public var JsonSchemaBuilder.example: JsonElement?
    get() = this[ExampleKeyword]
    set(value) { this[ExampleKeyword] = value }
