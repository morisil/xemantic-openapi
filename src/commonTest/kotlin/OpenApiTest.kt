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
import com.xemantic.json.schema.SchemaDiagnosticKind
import com.xemantic.json.schema.type
import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.sameAsJson
import com.xemantic.kotlin.test.should
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import org.intellij.lang.annotations.Language
import kotlin.test.Test
import kotlin.test.assertFailsWith

class OpenApiTest {

    private fun decode(@Language("json") json: String): OpenApi = Json.decodeFromString(json)

    private fun roundTrip(@Language("json") json: String) {
        // when
        val encoded = Json.encodeToJsonElement(OpenApi.serializer(), decode(json))

        // then
        assert(encoded == Json.parseToJsonElement(json))
    }

    @Test
    fun `should decode and encode back an OpenAPI 3_1 document`() = roundTrip(
        $$"""
        {
          "openapi": "3.1.0",
          "jsonSchemaDialect": "https://spec.openapis.org/oas/3.1/dialect/base",
          "info": {
            "title": "Pet Store",
            "summary": "Pets",
            "version": "1.0.0",
            "contact": { "name": "Support", "email": "support@example.com" },
            "license": { "name": "Apache 2.0", "identifier": "Apache-2.0" },
            "x-logo": { "url": "logo.png" }
          },
          "servers": [
            {
              "url": "https://{region}.example.com/v1",
              "variables": { "region": { "default": "eu", "enum": ["eu", "us"] } }
            }
          ],
          "security": [ { "apiKey": [] }, { "oauth": ["read", "write"] } ],
          "tags": [ { "name": "pets", "externalDocs": { "url": "https://example.com/pets" } } ],
          "paths": {
            "/pets/{petId}": {
              "parameters": [ { "$ref": "#/components/parameters/PetId" } ],
              "get": {
                "operationId": "getPet",
                "tags": ["pets"],
                "responses": {
                  "200": {
                    "description": "The pet",
                    "headers": { "X-Rate-Limit": { "schema": { "type": "integer" } } },
                    "content": {
                      "application/json": {
                        "schema": { "$ref": "#/components/schemas/Pet" },
                        "examples": { "cat": { "value": { "name": "Tom", "weight": 1.0 } } }
                      }
                    },
                    "links": { "owner": { "operationId": "getOwner", "parameters": { "id": "$response.body#/ownerId" } } }
                  },
                  "4XX": { "$ref": "#/components/responses/Error", "description": "Client error" },
                  "default": { "description": "Unexpected" },
                  "x-retry": true
                },
                "callbacks": {
                  "onChange": {
                    "{$request.body#/callbackUrl}": {
                      "post": { "requestBody": { "content": { "application/json": {} } }, "responses": { "202": { "description": "OK" } } }
                    }
                  }
                }
              }
            },
            "x-internal": true
          },
          "webhooks": {
            "newPet": { "post": { "requestBody": { "$ref": "#/components/requestBodies/Pet" } } }
          },
          "components": {
            "schemas": {
              "Pet": {
                "type": "object",
                "properties": { "name": { "type": "string" }, "weight": { "type": "number", "minimum": 0.0 } },
                "required": ["name"]
              }
            },
            "parameters": {
              "PetId": { "name": "petId", "in": "path", "required": true, "schema": { "type": "string" } }
            },
            "requestBodies": {
              "Pet": { "content": { "application/json": { "schema": { "$ref": "#/components/schemas/Pet" } } } }
            },
            "responses": {
              "Error": { "description": "Error" }
            },
            "securitySchemes": {
              "apiKey": { "type": "apiKey", "name": "X-API-Key", "in": "header" },
              "oauth": {
                "type": "oauth2",
                "flows": {
                  "authorizationCode": {
                    "authorizationUrl": "https://example.com/authorize",
                    "tokenUrl": "https://example.com/token",
                    "scopes": { "read": "Read pets", "write": "Write pets" }
                  }
                }
              }
            }
          }
        }
        """.trimIndent()
    )

    @Test
    fun `should decode and encode back an OpenAPI 3_2 document`() = roundTrip(
        $$"""
        {
          "openapi": "3.2.0",
          "$self": "https://example.com/openapi.json",
          "info": { "title": "Events", "version": "1" },
          "tags": [ { "name": "events", "summary": "Events", "kind": "nav" }, { "name": "stream", "parent": "events" } ],
          "paths": {
            "/events": {
              "query": { "responses": { "200": { "summary": "Found" } } },
              "additionalOperations": { "COPY": { "operationId": "copyEvents" } },
              "get": {
                "parameters": [ { "name": "filter", "in": "querystring", "content": { "application/json": { "schema": {} } } } ],
                "responses": {
                  "200": {
                    "content": {
                      "text/event-stream": { "itemSchema": { "type": "object" } },
                      "multipart/mixed": {
                        "prefixEncoding": [ { "contentType": "application/json" } ],
                        "itemEncoding": { "contentType": "image/png" }
                      },
                      "application/json": { "$ref": "#/components/mediaTypes/Event" }
                    }
                  }
                }
              }
            }
          },
          "components": {
            "mediaTypes": { "Event": { "schema": { "type": "object" } } },
            "examples": { "event": { "dataValue": { "id": 1 }, "serializedValue": "{\"id\":1}" } },
            "securitySchemes": {
              "oauth": {
                "type": "oauth2",
                "oauth2MetadataUrl": "https://example.com/.well-known/oauth-authorization-server",
                "deprecated": true,
                "flows": { "deviceAuthorization": { "deviceAuthorizationUrl": "https://example.com/device", "tokenUrl": "https://example.com/token", "scopes": {} } }
              }
            }
          }
        }
        """.trimIndent()
    )

    @Test
    fun `should decode a referenceable object with a ref field as a Reference`() {
        // when
        val openApi = decode(
            $$"""
            {
              "openapi": "3.1.0",
              "components": {
                "responses": {
                  "NotFound": { "description": "Not found" },
                  "Missing": { "$ref": "#/components/responses/NotFound", "summary": "Missing" }
                }
              }
            }
            """.trimIndent()
        )

        // then
        val responses = openApi.components?.responses
        assert(responses?.get("NotFound") is Response)
        assert((responses?.get("NotFound") as Response).description == "Not found")
        assert(responses["Missing"] is Reference)
        (responses["Missing"] as Reference) should {
            have(ref == "#/components/responses/NotFound")
            have(summary == "Missing")
        }
    }

    @Test
    fun `should split the default response from the status codes`() {
        // when
        val responses = decode(
            """
            {
              "openapi": "3.0.3",
              "paths": {
                "/": {
                  "get": {
                    "responses": {
                      "default": { "description": "Error" },
                      "200": { "description": "OK" },
                      "5XX": { "description": "Server error" }
                    }
                  }
                }
              }
            }
            """.trimIndent()
        ).paths?.pathItems?.get("/")?.get?.responses

        // then
        assert((responses?.default as Response).description == "Error")
        assert(responses.statusCodes?.keys == setOf("200", "5XX"))
        assert(responses.unknownProperties == null)
    }

    @Test
    fun `should list the operations of a path item`() {
        // given
        val item = PathItem {
            get = Operation { operationId = "list" }
            delete = Operation { operationId = "clear" }
            additionalOperations = mapOf("COPY" to Operation { operationId = "copy" })
        }

        // when
        val operations = item.operations

        // then
        assert(operations.mapValues { it.value.operationId } == mapOf("get" to "list", "delete" to "clear", "COPY" to "copy"))
    }

    @Test
    fun `should keep fields of invalid values and objects missing a required field in unknownProperties`() {
        // when
        val openApi = decode(
            """
            {
              "openapi": "3.1.0",
              "info": { "version": "1.0" },
              "paths": {
                "/pets": { "get": { "deprecated": "yes", "operationid": "listPets" } },
                "pets": {}
              }
            }
            """.trimIndent()
        )

        // then
        openApi should {
            have(info == null)
            have(unknownProperties?.keys == setOf("info"))
        }
        val operation = openApi.paths?.pathItems?.get("/pets")?.get
        assert(operation?.deprecated == null)
        assert(operation?.unknownProperties == mapOf(
            "deprecated" to JsonPrimitive("yes"),
            "operationid" to JsonPrimitive("listPets")
        ))
        assert(openApi.paths?.unknownProperties?.keys == setOf("pets"))
    }

    @Test
    fun `should diagnose the fields not recognized when decoding`() {
        // given
        val openApi = decode(
            """
            {
              "openapi": "3.1.0",
              "info": { "version": "1.0" },
              "paths": {
                "/pets": {
                  "get": {
                    "deprecated": "yes",
                    "operationid": "listPets",
                    "responses": {
                      "OK": { "description": "OK" },
                      "200": {
                        "description": "OK",
                        "content": { "application/json": { "schema": { "type": "array", "min_items": 1 } } }
                      }
                    }
                  }
                },
                "pets": {}
              }
            }
            """.trimIndent()
        )

        // when
        val diagnostics = openApi.diagnostics()

        // then
        val summary = diagnostics.map { "${it.kind} ${it.pointer}" }.toSet()
        assert(summary == setOf(
            "INVALID_VALUE /info",
            "UNKNOWN_KEYWORD /paths/pets",
            "INVALID_VALUE /paths/~1pets/get/deprecated",
            "MISSPELLED_KEYWORD /paths/~1pets/get/operationid",
            "UNKNOWN_KEYWORD /paths/~1pets/get/responses/OK",
            "MISSPELLED_KEYWORD /paths/~1pets/get/responses/200/content/application~1json/schema/min_items"
        ))
        assert(diagnostics.single { it.pointer == "/paths/pets" }.message == "Unknown field 'pets', expected a path starting with '/'")
        assert(diagnostics.single { it.pointer == "/info" }.kind == SchemaDiagnosticKind.INVALID_VALUE)
    }

    @Test
    fun `should report no diagnostics of a valid document`() {
        // given
        val openApi = decode(
            $$"""
            {
              "openapi": "3.1.0",
              "info": { "title": "API", "version": "1" },
              "paths": { "/": { "get": { "responses": { "200": { "$ref": "#/components/responses/OK" } } } } },
              "components": { "responses": { "OK": { "description": "OK" } } }
            }
            """.trimIndent()
        )

        // when
        val diagnostics = openApi.diagnostics()

        // then
        assert(diagnostics.isEmpty())
    }

    @Test
    fun `should keep number literals as written`() = roundTrip(
        """
        {
          "openapi": "3.0.0",
          "components": {
            "examples": { "price": { "value": { "amount": 1.0, "tiny": 1e-9, "big": 12345678901234567890 } } }
          },
          "x-version": 2.0
        }
        """.trimIndent()
    )

    @Test
    fun `should fail to decode a document without the openapi version`() {
        // when
        val exception = assertFailsWith<SerializationException> {
            decode("""{ "swagger": "2.0" }""")
        }

        // then
        assert(exception.message!!.startsWith("Cannot decode OpenApi"))
    }

    @Test
    fun `should encode a document built with the DSL`() {
        // given
        val openApi = OpenApi {
            openapi = "3.1.0"
            info = Info {
                title = "Pets"
                version = "1.0"
            }
            paths = Paths {
                pathItems = mapOf(
                    "/pets" to PathItem {
                        get = Operation {
                            operationId = "listPets"
                            parameters = listOf(
                                Parameter {
                                    name = "limit"
                                    location = ParameterLocation.Query
                                    schema = JsonSchema { type(JsonType.Integer) }
                                }
                            )
                            responses = Responses {
                                statusCodes = mapOf(
                                    "200" to Response {
                                        description = "The pets"
                                        content = mapOf(
                                            "application/json" to MediaType {
                                                schema = JsonSchema { ref = "#/components/schemas/Pets" }
                                            }
                                        )
                                    }
                                )
                                default = Reference { ref = "#/components/responses/Error" }
                            }
                        }
                    }
                )
            }
        }

        // when
        val encoded = openApi.toString()

        // then
        encoded sameAsJson $$"""
            {
              "openapi": "3.1.0",
              "info": {
                "title": "Pets",
                "version": "1.0"
              },
              "paths": {
                "/pets": {
                  "get": {
                    "operationId": "listPets",
                    "parameters": [
                      {
                        "name": "limit",
                        "in": "query",
                        "schema": {
                          "type": "integer"
                        }
                      }
                    ],
                    "responses": {
                      "default": {
                        "$ref": "#/components/responses/Error"
                      },
                      "200": {
                        "description": "The pets",
                        "content": {
                          "application/json": {
                            "schema": {
                              "$ref": "#/components/schemas/Pets"
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
        """.trimIndent()
    }

}
