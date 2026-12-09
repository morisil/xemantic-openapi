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
import com.xemantic.json.schema.ObjectCodec
import com.xemantic.json.schema.Schema
import com.xemantic.json.schema.SchemaDiagnostic
import com.xemantic.json.schema.SchemaDiagnosticKind
import com.xemantic.json.schema.copy
import com.xemantic.json.schema.escapeJsonPointer
import com.xemantic.json.schema.diagnostics
import com.xemantic.json.schema.unknownPropertyDiagnostics
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/**
 * Reports the fields of this document, of all its objects, and of all its schemas,
 * which were not recognized when it was decoded, and are therefore kept in `unknownProperties`.
 *
 * Decoding a document never fails on such fields, so this is the way to find out about them.
 * The [SchemaDiagnostic.pointer]s are relative to the document, e.g. `/paths/~1pets/get/operationid`.
 */
public fun OpenApi.diagnostics(): List<SchemaDiagnostic> = buildList {
    DiagnosticsCollector(this).openApi(this@diagnostics)
}

private class DiagnosticsCollector(private val diagnostics: MutableList<SchemaDiagnostic>) {

    fun openApi(openApi: OpenApi) {
        report(openApi.unknownProperties, OpenApiSerializer.codec, "")
        openApi.info?.let { info(it, "/info") }
        servers(openApi.servers, "/servers")
        openApi.paths?.let { paths(it, "/paths") }
        openApi.webhooks?.forEach { [name, item] -> pathItem(item, "/webhooks/${name.escapeJsonPointer()}") }
        openApi.components?.let { components(it, "/components") }
        openApi.tags?.forEachIndexed { index, tag -> tag(tag, "/tags/$index") }
        externalDocs(openApi.externalDocs, "/externalDocs")
    }

    private fun info(info: Info, pointer: String) {
        report(info.unknownProperties, InfoSerializer.codec, pointer)
        info.contact?.let { report(it.unknownProperties, ContactSerializer.codec, "$pointer/contact") }
        info.license?.let { report(it.unknownProperties, LicenseSerializer.codec, "$pointer/license") }
    }

    private fun servers(servers: List<Server>?, pointer: String) {
        servers?.forEachIndexed { index, server -> server(server, "$pointer/$index") }
    }

    private fun server(server: Server, pointer: String) {
        report(server.unknownProperties, ServerSerializer.codec, pointer)
        server.variables.forEachEntry("$pointer/variables") { variable, location ->
            report(variable.unknownProperties, ServerVariableSerializer.codec, location)
        }
    }

    private fun tag(tag: Tag, pointer: String) {
        report(tag.unknownProperties, TagSerializer.codec, pointer)
        externalDocs(tag.externalDocs, "$pointer/externalDocs")
    }

    private fun externalDocs(externalDocs: ExternalDocumentation?, pointer: String) {
        if (externalDocs != null) report(externalDocs.unknownProperties, ExternalDocumentationSerializer.codec, pointer)
    }

    private fun components(components: Components, pointer: String) {
        report(components.unknownProperties, ComponentsSerializer.codec, pointer)
        components.schemas.forEachEntry("$pointer/schemas", ::schema)
        components.responses.forEachEntry("$pointer/responses") { it, at -> referenceable(it, at, ::response) }
        components.parameters.forEachEntry("$pointer/parameters") { it, at -> referenceable(it, at, ::parameter) }
        components.examples.forEachEntry("$pointer/examples") { it, at -> referenceable(it, at, ::example) }
        components.requestBodies.forEachEntry("$pointer/requestBodies") { it, at -> referenceable(it, at, ::requestBody) }
        components.headers.forEachEntry("$pointer/headers") { it, at -> referenceable(it, at, ::header) }
        components.securitySchemes.forEachEntry("$pointer/securitySchemes") { it, at ->
            referenceable(it, at, ::securityScheme)
        }
        components.links.forEachEntry("$pointer/links") { it, at -> referenceable(it, at, ::link) }
        components.callbacks.forEachEntry("$pointer/callbacks") { it, at -> referenceable(it, at, ::callback) }
        components.pathItems.forEachEntry("$pointer/pathItems", ::pathItem)
        components.mediaTypes.forEachEntry("$pointer/mediaTypes") { it, at -> referenceable(it, at, ::mediaType) }
    }

    private fun paths(paths: Paths, pointer: String) {
        reportPatterned(paths.unknownProperties, PathsSerializer, pointer)
        paths.pathItems.forEachEntry(pointer, ::pathItem)
    }

    private fun pathItem(item: PathItem, pointer: String) {
        report(item.unknownProperties, PathItemSerializer.codec, pointer)
        servers(item.servers, "$pointer/servers")
        parameters(item.parameters, "$pointer/parameters")
        listOf(
            "get" to item.get,
            "put" to item.put,
            "post" to item.post,
            "delete" to item.delete,
            "options" to item.options,
            "head" to item.head,
            "patch" to item.patch,
            "trace" to item.trace,
            "query" to item.query
        ).forEach { [method, operation] ->
            if (operation != null) operation(operation, "$pointer/$method")
        }
        item.additionalOperations.forEachEntry("$pointer/additionalOperations", ::operation)
    }

    private fun operation(operation: Operation, pointer: String) {
        report(operation.unknownProperties, OperationSerializer.codec, pointer)
        externalDocs(operation.externalDocs, "$pointer/externalDocs")
        parameters(operation.parameters, "$pointer/parameters")
        operation.requestBody?.let { referenceable(it, "$pointer/requestBody", ::requestBody) }
        operation.responses?.let { responses(it, "$pointer/responses") }
        operation.callbacks.forEachEntry("$pointer/callbacks") { it, at -> referenceable(it, at, ::callback) }
        servers(operation.servers, "$pointer/servers")
    }

    private fun parameters(parameters: List<Referenceable<Parameter>>?, pointer: String) {
        parameters?.forEachIndexed { index, parameter -> referenceable(parameter, "$pointer/$index", ::parameter) }
    }

    private fun responses(responses: Responses, pointer: String) {
        reportPatterned(responses.unknownProperties, ResponsesSerializer, pointer)
        responses.default?.let { referenceable(it, "$pointer/default", ::response) }
        responses.statusCodes.forEachEntry(pointer) { it, at -> referenceable(it, at, ::response) }
    }

    private fun response(response: Response, pointer: String) {
        report(response.unknownProperties, ResponseSerializer.codec, pointer)
        response.headers.forEachEntry("$pointer/headers") { it, at -> referenceable(it, at, ::header) }
        content(response.content, "$pointer/content")
        response.links.forEachEntry("$pointer/links") { it, at -> referenceable(it, at, ::link) }
    }

    private fun callback(callback: Callback, pointer: String) {
        reportPatterned(callback.unknownProperties, CallbackSerializer, pointer)
        callback.pathItems.forEachEntry(pointer, ::pathItem)
    }

    private fun parameter(parameter: Parameter, pointer: String) {
        report(parameter.unknownProperties, ParameterSerializer.codec, pointer)
        if (parameter.location is ParameterLocation.Unknown) {
            unknownValue(pointer, "in", "Unknown parameter location '${parameter.location}'")
        }
        style(parameter.style, pointer)
        parameter.schema?.let { schema(it, "$pointer/schema") }
        examples(parameter.examples, "$pointer/examples")
        content(parameter.content, "$pointer/content")
    }

    private fun header(header: Header, pointer: String) {
        report(header.unknownProperties, HeaderSerializer.codec, pointer)
        style(header.style, pointer)
        header.schema?.let { schema(it, "$pointer/schema") }
        examples(header.examples, "$pointer/examples")
        content(header.content, "$pointer/content")
    }

    private fun requestBody(requestBody: RequestBody, pointer: String) {
        report(requestBody.unknownProperties, RequestBodySerializer.codec, pointer)
        content(requestBody.content, "$pointer/content")
    }

    private fun content(content: Map<String, Referenceable<MediaType>>?, pointer: String) {
        content.forEachEntry(pointer) { it, at -> referenceable(it, at, ::mediaType) }
    }

    private fun mediaType(mediaType: MediaType, pointer: String) {
        report(mediaType.unknownProperties, MediaTypeSerializer.codec, pointer)
        mediaType.schema?.let { schema(it, "$pointer/schema") }
        mediaType.itemSchema?.let { schema(it, "$pointer/itemSchema") }
        examples(mediaType.examples, "$pointer/examples")
        encodings(mediaType.encoding, mediaType.prefixEncoding, mediaType.itemEncoding, pointer)
    }

    private fun encoding(encoding: Encoding, pointer: String) {
        report(encoding.unknownProperties, EncodingSerializer.codec, pointer)
        style(encoding.style, pointer)
        encoding.headers.forEachEntry("$pointer/headers") { it, at -> referenceable(it, at, ::header) }
        encodings(encoding.encoding, encoding.prefixEncoding, encoding.itemEncoding, pointer)
    }

    private fun encodings(
        encoding: Map<String, Encoding>?,
        prefixEncoding: List<Encoding>?,
        itemEncoding: Encoding?,
        pointer: String
    ) {
        encoding.forEachEntry("$pointer/encoding", ::encoding)
        prefixEncoding?.forEachIndexed { index, it -> encoding(it, "$pointer/prefixEncoding/$index") }
        itemEncoding?.let { encoding(it, "$pointer/itemEncoding") }
    }

    private fun examples(examples: Map<String, Referenceable<Example>>?, pointer: String) {
        examples.forEachEntry(pointer) { it, at -> referenceable(it, at, ::example) }
    }

    private fun example(example: Example, pointer: String) {
        report(example.unknownProperties, ExampleSerializer.codec, pointer)
    }

    private fun link(link: Link, pointer: String) {
        report(link.unknownProperties, LinkSerializer.codec, pointer)
        link.server?.let { server(it, "$pointer/server") }
    }

    private fun securityScheme(scheme: SecurityScheme, pointer: String) {
        report(scheme.unknownProperties, SecuritySchemeSerializer.codec, pointer)
        if (scheme.type is SecuritySchemeType.Unknown) {
            unknownValue(pointer, "type", "Unknown security scheme type '${scheme.type}'")
        }
        // an API key is never in the path, or the whole query string, but only an unknown name is reported
        if (scheme.location is ParameterLocation.Unknown) {
            unknownValue(pointer, "in", "Unknown API key location '${scheme.location}'")
        }
        scheme.flows?.let { flows ->
            report(flows.unknownProperties, OAuthFlowsSerializer.codec, "$pointer/flows")
            listOf(
                "implicit" to flows.implicit,
                "password" to flows.password,
                "clientCredentials" to flows.clientCredentials,
                "authorizationCode" to flows.authorizationCode,
                "deviceAuthorization" to flows.deviceAuthorization
            ).forEach { [name, flow] ->
                if (flow != null) report(flow.unknownProperties, OAuthFlowSerializer.codec, "$pointer/flows/$name")
            }
        }
    }

    private fun schema(schema: Schema, pointer: String) {
        schema.diagnostics(OpenApiVocabulary).mapTo(diagnostics) { diagnostic ->
            diagnostic.copy { this.pointer = pointer + diagnostic.pointer }
        }
    }

    private fun <T : Referenceable<T>> referenceable(
        referenceable: Referenceable<T>,
        pointer: String,
        diagnose: (T, String) -> Unit
    ) {
        when (referenceable) {
            is Reference -> report(referenceable.unknownProperties, ReferenceSerializer.codec, pointer)
            else -> @Suppress("UNCHECKED_CAST") diagnose(referenceable as T, pointer)
        }
    }

    private fun report(unknownProperties: Map<String, JsonElement>?, codec: ObjectCodec<*, *>, pointer: String) {
        diagnostics += unknownPropertyDiagnostics(unknownProperties, codec, pointer)
    }

    private fun style(style: ParameterStyle?, pointer: String) {
        if (style is ParameterStyle.Unknown) unknownValue(pointer, "style", "Unknown style '$style'")
    }

    private fun unknownValue(pointer: String, field: String, message: String) {
        diagnostics += SchemaDiagnostic {
            this.pointer = "$pointer/$field"
            keyword = field
            kind = SchemaDiagnosticKind.UNKNOWN_VALUE
            this.message = message
        }
    }

    private fun reportPatterned(
        unknownProperties: Map<String, JsonElement>?,
        serializer: PatternedObjectSerializer<*, *>,
        pointer: String
    ) {
        unknownProperties?.forEach { [field, value] ->
            diagnostics += SchemaDiagnostic {
                this.pointer = "$pointer/${field.escapeJsonPointer()}"
                keyword = field
                if (serializer.isPatterned(field)) {
                    kind = SchemaDiagnosticKind.INVALID_VALUE
                    message = "Invalid value of '$field': ${serializer.decodingError(Json, value)}"
                } else {
                    kind = SchemaDiagnosticKind.UNKNOWN_KEYWORD
                    message = "Unknown field '$field', expected ${serializer.pattern}"
                }
            }
        }
    }

    private inline fun <V> Map<String, V>?.forEachEntry(pointer: String, diagnose: (V, String) -> Unit) {
        this?.forEach { [name, value] -> diagnose(value, "$pointer/${name.escapeJsonPointer()}") }
    }

}
