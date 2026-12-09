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

import com.xemantic.json.schema.JsonSchema
import com.xemantic.json.schema.JsonType
import com.xemantic.json.schema.Schema
import com.xemantic.json.schema.SchemaDiagnostic
import com.xemantic.json.schema.SchemaDiagnosticKind
import com.xemantic.json.schema.copy
import com.xemantic.json.schema.diagnostics
import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement
import org.intellij.lang.annotations.Language
import kotlin.test.Test

class SchemaKeywordsTest {

    private fun decode(@Language("json") json: String): JsonSchema = Json.decodeFromString<Schema>(json) as JsonSchema

    @Test
    fun `should read the keywords OpenAPI adds to a schema`() {
        // given
        val json = $$"""
            {
              "oneOf": [
                { "$ref": "#/components/schemas/Cat" },
                { "$ref": "#/components/schemas/Dog" }
              ],
              "discriminator": {
                "propertyName": "petType",
                "mapping": { "cat": "#/components/schemas/Cat" },
                "x-internal": true
              },
              "xml": { "name": "pet", "wrapped": true },
              "externalDocs": { "url": "https://example.com/pets" },
              "nullable": true,
              "example": { "petType": "cat", "weight": 1.0 }
            }
        """

        // when
        val schema = decode(json)

        // then
        schema should {
            have(discriminator == Discriminator {
                propertyName = "petType"
                mapping = mapOf("cat" to "#/components/schemas/Cat")
                extensions = mapOf("x-internal" to JsonPrimitive(true))
            })
            have(xml == Xml { name = "pet"; wrapped = true })
            have(externalDocs == ExternalDocumentation { url = "https://example.com/pets" })
            have(nullable == true)
            have(example == Json.parseToJsonElement("""{"petType":"cat","weight":1.0}"""))
        }
        assert(Json.encodeToJsonElement<Schema>(schema) == Json.parseToJsonElement(json))
    }

    @Test
    fun `should read absent and invalid keywords as null`() {
        // when
        val schema = decode("""{"discriminator":{"mapping":{"cat":"Cat"}},"nullable":"yes"}""")

        // then
        schema should {
            // the required propertyName is missing
            have(discriminator == null)
            have(nullable == null)
            have(xml == null)
            have(externalDocs == null)
            have(example == null)
            have(unknownProperties!!.keys == setOf("discriminator", "nullable"))
        }
    }

    @Test
    fun `should build a schema with the keywords OpenAPI adds`() {
        // when
        val schema = JsonSchema(JsonType.Object) {
            discriminator = Discriminator { propertyName = "petType" }
            xml = Xml { name = "pet" }
            externalDocs = ExternalDocumentation { url = "https://example.com/pets" }
            nullable = true
            example = JsonPrimitive(1.5)
        }

        // then
        assert(
            schema == decode(
                """
                {
                  "type": "object",
                  "discriminator": { "propertyName": "petType" },
                  "xml": { "name": "pet" },
                  "externalDocs": { "url": "https://example.com/pets" },
                  "nullable": true,
                  "example": 1.5
                }
                """.trimIndent()
            )
        )
    }

    @Test
    fun `should change and remove the keywords OpenAPI adds when copying a schema`() {
        // given
        val schema = decode("""{"type":"string","nullable":true,"example":"foo"}""")

        // when
        val copy = schema.copy {
            nullable = nullable != true
            example = null
        }

        // then
        assert(copy == decode("""{"type":"string","nullable":false}"""))
    }

    @Test
    fun `should not report the keywords OpenAPI adds to a schema`() {
        // given
        val schema = decode(
            """
            {
              "nullable": true,
              "example": 1,
              "properties": {
                "pet": {
                  "discriminator": { "propertyName": "petType" },
                  "xml": { "name": "pet" },
                  "externalDocs": { "url": "https://example.com/pets" }
                }
              }
            }
            """.trimIndent()
        )

        // when
        val diagnostics = schema.diagnostics(OpenApiVocabulary)

        // then
        assert(diagnostics.isEmpty())
        assert(schema.diagnostics().size == 5)
    }

    @Test
    fun `should report what is not recognized in the keywords OpenAPI adds to a schema`() {
        // given
        val schema = decode(
            """
            {
              "nullable": "yes",
              "discriminator": { "propertyName": "kind", "propertyname": "kind" },
              "xml": { "name": 1 },
              "externalDocs": { "url": "https://example.com", "foo": "bar" }
            }
            """
        )

        // when
        val diagnostics = schema.diagnostics(OpenApiVocabulary)

        // then
        assert(
            diagnostics == listOf(
                SchemaDiagnostic {
                    pointer = "/nullable"
                    keyword = "nullable"
                    kind = SchemaDiagnosticKind.INVALID_VALUE
                    message = "Invalid value of 'nullable': Expected a JSON boolean"
                },
                SchemaDiagnostic {
                    pointer = "/discriminator/propertyname"
                    keyword = "propertyname"
                    kind = SchemaDiagnosticKind.MISSPELLED_KEYWORD
                    message = "Unknown keyword 'propertyname', did you mean 'propertyName'?"
                },
                SchemaDiagnostic {
                    pointer = "/xml/name"
                    keyword = "name"
                    kind = SchemaDiagnosticKind.INVALID_VALUE
                    message = "Invalid value of 'name': Expected a JSON string, but was: 1"
                },
                SchemaDiagnostic {
                    pointer = "/externalDocs/foo"
                    keyword = "foo"
                    kind = SchemaDiagnosticKind.UNKNOWN_KEYWORD
                    message = "Unknown keyword 'foo'"
                }
            )
        )
    }

    @Test
    fun `should not report the keywords OpenAPI adds to the schemas of a document`() {
        // given
        val openApi = Json.decodeFromString<OpenApi>(
            """
            {
              "openapi": "3.0.3",
              "info": { "title": "Pets", "version": "1" },
              "paths": {},
              "components": {
                "schemas": {
                  "Pet": {
                    "type": "object",
                    "nullable": true,
                    "discriminator": { "propertyName": "petType", "property_name": "petType" }
                  }
                }
              }
            }
            """.trimIndent()
        )

        // when
        val diagnostics = openApi.diagnostics()

        // then
        assert(diagnostics.map { "${it.kind} ${it.pointer}" } == listOf(
            "MISSPELLED_KEYWORD /components/schemas/Pet/discriminator/property_name"
        ))
    }

}
