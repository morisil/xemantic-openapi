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

import com.xemantic.json.schema.SchemaDiagnostic
import com.xemantic.json.schema.SchemaDiagnosticKind
import com.xemantic.kotlin.test.assert
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import org.intellij.lang.annotations.Language
import kotlin.test.Test

class ValuesTest {

    private val document = decode(
        """
        {
          "openapi": "3.2.0",
          "components": {
            "parameters": {
              "Known": { "name": "ids", "in": "query", "style": "pipeDelimited" },
              "Unknown": { "name": "ids", "in": "body", "style": "tabDelimited" },
              "Invalid": { "name": "ids", "in": "query", "style": true }
            },
            "headers": {
              "Known": { "style": "simple" },
              "Unknown": { "style": "plain" }
            },
            "mediaTypes": {
              "Form": {
                "encoding": {
                  "known": { "style": "deepObject" },
                  "unknown": { "style": "flat" }
                }
              }
            },
            "securitySchemes": {
              "Known": { "type": "apiKey", "name": "key", "in": "header" },
              "Unknown": { "type": "saml", "name": "key", "in": "body" },
              "Http": { "type": "http", "scheme": "Bearer" }
            }
          }
        }
        """.trimIndent()
    )

    private fun decode(@Language("json") json: String): OpenApi = Json.decodeFromString(json)

    private fun parameter(name: String) = document.components!!.parameters!![name] as Parameter

    private fun header(name: String) = document.components!!.headers!![name] as Header

    private fun encoding(name: String) = (document.components!!.mediaTypes!!["Form"] as MediaType).encoding!![name]!!

    private fun securityScheme(name: String) = document.components!!.securitySchemes!![name] as SecurityScheme

    @Test
    fun `should decode the known values as their objects`() {
        assert(parameter("Known").location == ParameterLocation.Query)
        assert(parameter("Known").style == ParameterStyle.PipeDelimited)
        assert(header("Known").style == ParameterStyle.Simple)
        assert(encoding("known").style == ParameterStyle.DeepObject)
        assert(securityScheme("Known").type == SecuritySchemeType.ApiKey)
        assert(securityScheme("Known").location == ParameterLocation.Header)
    }

    @Test
    fun `should keep the values not known as Unknown ones`() {
        assert(parameter("Unknown").location is ParameterLocation.Unknown)
        assert(parameter("Unknown").location.name == "body")
        assert(parameter("Unknown").style is ParameterStyle.Unknown)
        assert(parameter("Unknown").style?.name == "tabDelimited")
        assert(header("Unknown").style == ParameterStyle.of("plain"))
        assert(encoding("unknown").style == ParameterStyle.of("flat"))
        assert(securityScheme("Unknown").type is SecuritySchemeType.Unknown)
        assert(securityScheme("Unknown").type.name == "saml")
        assert(securityScheme("Unknown").location == ParameterLocation.of("body"))
    }

    @Test
    fun `should keep the HTTP authentication scheme as it is written`() {
        assert(securityScheme("Http").scheme == "Bearer")
    }

    @Test
    fun `should keep a value of a wrong type in unknownProperties`() {
        assert(parameter("Invalid").style == null)
        assert(parameter("Invalid").unknownProperties == mapOf("style" to JsonPrimitive(true)))
    }

    @Test
    fun `should encode the document back unchanged`() {
        // when
        val encoded = Json.encodeToJsonElement(OpenApi.serializer(), document)

        // then
        assert(decode(encoded.toString()).toString() == document.toString())
        assert(encoded.toString().contains(""""in":"body","style":"tabDelimited""""))
    }

    @Test
    fun `should resolve every known name to the object of this name`() {
        assert(
            listOf(
                ParameterLocation.Query,
                ParameterLocation.Header,
                ParameterLocation.Path,
                ParameterLocation.Cookie,
                ParameterLocation.Querystring
            ).all { ParameterLocation.of(it.name) === it }
        )
        assert(
            listOf(
                ParameterStyle.Matrix,
                ParameterStyle.Label,
                ParameterStyle.Simple,
                ParameterStyle.Form,
                ParameterStyle.SpaceDelimited,
                ParameterStyle.PipeDelimited,
                ParameterStyle.DeepObject,
                ParameterStyle.Cookie
            ).all { ParameterStyle.of(it.name) === it }
        )
        assert(
            listOf(
                SecuritySchemeType.ApiKey,
                SecuritySchemeType.Http,
                SecuritySchemeType.MutualTls,
                SecuritySchemeType.OAuth2,
                SecuritySchemeType.OpenIdConnect
            ).all { SecuritySchemeType.of(it.name) === it }
        )
    }

    @Test
    fun `should compare Unknown values by name`() {
        assert(ParameterStyle.of("flat") == ParameterStyle.of("flat"))
        assert(ParameterStyle.of("flat").hashCode() == ParameterStyle.of("flat").hashCode())
        assert(ParameterStyle.of("flat") != ParameterStyle.of("plain"))
        assert(ParameterStyle.of("flat").toString() == "flat")
    }

    @Test
    fun `should report the values not known`() {
        // when
        val diagnostics = document.diagnostics()

        // then
        assert(
            diagnostics.filter { it.kind == SchemaDiagnosticKind.UNKNOWN_VALUE } == listOf(
                unknownValue("/components/parameters/Unknown/in", "in", "Unknown parameter location 'body'"),
                unknownValue("/components/parameters/Unknown/style", "style", "Unknown style 'tabDelimited'"),
                unknownValue("/components/headers/Unknown/style", "style", "Unknown style 'plain'"),
                unknownValue("/components/securitySchemes/Unknown/type", "type", "Unknown security scheme type 'saml'"),
                unknownValue("/components/securitySchemes/Unknown/in", "in", "Unknown API key location 'body'"),
                unknownValue("/components/mediaTypes/Form/encoding/unknown/style", "style", "Unknown style 'flat'")
            )
        )
    }

    private fun unknownValue(pointer: String, keyword: String, message: String) = SchemaDiagnostic {
        this.pointer = pointer
        this.keyword = keyword
        kind = SchemaDiagnosticKind.UNKNOWN_VALUE
        this.message = message
    }

}
