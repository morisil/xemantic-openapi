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

import com.xemantic.json.schema.InternalJsonSchemaApi
import com.xemantic.json.schema.StrictStringSerializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/*
 * The values of the fields whose set the specification extends from version to version.
 * A name this library does not know is kept as an Unknown value, never rejected,
 * so a document of a newer OpenAPI version is still encoded back unchanged.
 */

/**
 * The location of a [Parameter], or of the API key of a [SecurityScheme], as named by their `in` field.
 *
 * A name this library does not know, e.g. the `body` of Swagger 2.0, is kept as an [Unknown] location.
 *
 * @property name the name of this location, as written in a document, e.g. `query`.
 */
@Serializable(with = ParameterLocationSerializer::class)
public sealed class ParameterLocation(public val name: String) {

    /** The `query` location: a parameter appended to the URL, e.g. `/items?id=1`. */
    public data object Query : ParameterLocation("query")

    /** The `header` location: a request header. */
    public data object Header : ParameterLocation("header")

    /** The `path` location: a part of the path of the operation, e.g. `/items/{itemId}`. */
    public data object Path : ParameterLocation("path")

    /** The `cookie` location: a cookie sent with the request. */
    public data object Cookie : ParameterLocation("cookie")

    /** The `querystring` location of OpenAPI 3.2: the whole query string, as a single parameter. */
    public data object Querystring : ParameterLocation("querystring")

    /**
     * A location of a name this library does not know.
     *
     * It can be obtained only with [ParameterLocation.of], so a known name never becomes an unknown location.
     */
    public class Unknown internal constructor(name: String) : ParameterLocation(name) {

        override fun equals(other: Any?): Boolean = other is Unknown && other.name == name

        override fun hashCode(): Int = name.hashCode()

    }

    final override fun toString(): String = name

    public companion object {

        /**
         * The location of the given [name], or an [Unknown] one if the name is not known.
         */
        // a `when`, not a list of the objects: on the JVM such a list, built while
        // the first object initializes its superclass, would hold `null` in its place
        public fun of(name: String): ParameterLocation = when (name) {
            "query" -> Query
            "header" -> Header
            "path" -> Path
            "cookie" -> Cookie
            "querystring" -> Querystring
            else -> Unknown(name)
        }

    }

}

/**
 * The style of serialization of a [Parameter], a [Header] or an [Encoding], as named by their `style` field.
 *
 * A name this library does not know is kept as an [Unknown] style.
 *
 * @property name the name of this style, as written in a document, e.g. `form`.
 */
@Serializable(with = ParameterStyleSerializer::class)
public sealed class ParameterStyle(public val name: String) {

    /** The `matrix` style of a path parameter, e.g. `;color=blue`. */
    public data object Matrix : ParameterStyle("matrix")

    /** The `label` style of a path parameter, e.g. `.blue`. */
    public data object Label : ParameterStyle("label")

    /** The `simple` style of a path parameter or a header, e.g. `blue,black`. */
    public data object Simple : ParameterStyle("simple")

    /** The `form` style of a query parameter or a cookie, e.g. `color=blue`. */
    public data object Form : ParameterStyle("form")

    /** The `spaceDelimited` style of a query parameter, e.g. `color=blue%20black`. */
    public data object SpaceDelimited : ParameterStyle("spaceDelimited")

    /** The `pipeDelimited` style of a query parameter, e.g. `color=blue%7Cblack`. */
    public data object PipeDelimited : ParameterStyle("pipeDelimited")

    /** The `deepObject` style of a query parameter, e.g. `color%5BR%5D=100`. */
    public data object DeepObject : ParameterStyle("deepObject")

    /** The `cookie` style of OpenAPI 3.2: a cookie parameter, e.g. `color=blue; size=1`. */
    public data object Cookie : ParameterStyle("cookie")

    /**
     * A style of a name this library does not know.
     *
     * It can be obtained only with [ParameterStyle.of], so a known name never becomes an unknown style.
     */
    public class Unknown internal constructor(name: String) : ParameterStyle(name) {

        override fun equals(other: Any?): Boolean = other is Unknown && other.name == name

        override fun hashCode(): Int = name.hashCode()

    }

    final override fun toString(): String = name

    public companion object {

        /**
         * The style of the given [name], or an [Unknown] one if the name is not known.
         */
        // a `when`, not a list of the objects, see ParameterLocation.of
        public fun of(name: String): ParameterStyle = when (name) {
            "matrix" -> Matrix
            "label" -> Label
            "simple" -> Simple
            "form" -> Form
            "spaceDelimited" -> SpaceDelimited
            "pipeDelimited" -> PipeDelimited
            "deepObject" -> DeepObject
            "cookie" -> Cookie
            else -> Unknown(name)
        }

    }

}

/**
 * The type of a [SecurityScheme], as named by its `type` field.
 *
 * A name this library does not know is kept as an [Unknown] type.
 *
 * @property name the name of this type, as written in a document, e.g. `apiKey`.
 */
@Serializable(with = SecuritySchemeTypeSerializer::class)
public sealed class SecuritySchemeType(public val name: String) {

    /** The `apiKey` type: a key sent in a header, a query parameter or a cookie. */
    public data object ApiKey : SecuritySchemeType("apiKey")

    /** The `http` type: an HTTP authentication, e.g. of the `bearer` scheme. */
    public data object Http : SecuritySchemeType("http")

    /** The `mutualTLS` type of OpenAPI 3.1: a client certificate. */
    public data object MutualTls : SecuritySchemeType("mutualTLS")

    /** The `oauth2` type. */
    public data object OAuth2 : SecuritySchemeType("oauth2")

    /** The `openIdConnect` type. */
    public data object OpenIdConnect : SecuritySchemeType("openIdConnect")

    /**
     * A type of a name this library does not know.
     *
     * It can be obtained only with [SecuritySchemeType.of], so a known name never becomes an unknown type.
     */
    public class Unknown internal constructor(name: String) : SecuritySchemeType(name) {

        override fun equals(other: Any?): Boolean = other is Unknown && other.name == name

        override fun hashCode(): Int = name.hashCode()

    }

    final override fun toString(): String = name

    public companion object {

        /**
         * The type of the given [name], or an [Unknown] one if the name is not known.
         */
        // a `when`, not a list of the objects, see ParameterLocation.of
        public fun of(name: String): SecuritySchemeType = when (name) {
            "apiKey" -> ApiKey
            "http" -> Http
            "mutualTLS" -> MutualTls
            "oauth2" -> OAuth2
            "openIdConnect" -> OpenIdConnect
            else -> Unknown(name)
        }

    }

}

internal object ParameterLocationSerializer : NamedValueSerializer<ParameterLocation>(
    "ParameterLocation", ParameterLocation::of, ParameterLocation::name
)

internal object ParameterStyleSerializer : NamedValueSerializer<ParameterStyle>(
    "ParameterStyle", ParameterStyle::of, ParameterStyle::name
)

internal object SecuritySchemeTypeSerializer : NamedValueSerializer<SecuritySchemeType>(
    "SecuritySchemeType", SecuritySchemeType::of, SecuritySchemeType::name
)

/**
 * Writes a value as its name, and reads it strictly: only from a JSON string.
 */
internal abstract class NamedValueSerializer<T>(
    name: String,
    private val of: (String) -> T,
    private val nameOf: (T) -> String
) : KSerializer<T> {

    final override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor(
        serialName = "com.xemantic.openapi.$name",
        kind = PrimitiveKind.STRING
    )

    final override fun serialize(encoder: Encoder, value: T) {
        encoder.encodeString(nameOf(value))
    }

    @OptIn(InternalJsonSchemaApi::class)
    final override fun deserialize(decoder: Decoder): T = of(StrictStringSerializer.deserialize(decoder))

}
