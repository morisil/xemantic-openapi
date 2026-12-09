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
import com.xemantic.json.schema.JsonValueSerializer
import com.xemantic.json.schema.Keyword
import com.xemantic.json.schema.ObjectCodec
import com.xemantic.json.schema.ObjectCodecSerializer
import com.xemantic.json.schema.Schema
import com.xemantic.json.schema.StrictBooleanSerializer
import com.xemantic.json.schema.StrictStringSerializer
import com.xemantic.json.schema.asJsonDecoder
import com.xemantic.json.schema.asJsonEncoder
import com.xemantic.json.schema.keepingNumbers
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/*
 * The objects of this model are read and written by the ObjectCodecs of xemantic-json-schema:
 * tables of their fields, decoding leniently into `unknownProperties` what does not fit,
 * so that decoding never fails on a JSON object, and encoding gives the decoded object back.
 * The objects whose fields are patterned (Paths, Responses, Callback) have a serializer of their own,
 * and a Referenceable is decoded as a Reference when it has a `$ref` field.
 */

private const val REF = $$"$ref"

private fun serialName(name: String): String = "com.xemantic.openapi.$name"

// the serializers of the objects

internal object OpenApiSerializer : ObjectCodecSerializer<OpenApi>("OpenApi", serialName("OpenApi")) {
    override val codec: ObjectCodec<OpenApi, OpenApiBuilder> by lazy { openApiCodec() }
}

internal object InfoSerializer : ObjectCodecSerializer<Info>("Info", serialName("Info")) {
    override val codec: ObjectCodec<Info, InfoBuilder> by lazy { infoCodec() }
}

internal object ContactSerializer : ObjectCodecSerializer<Contact>("Contact", serialName("Contact")) {
    override val codec: ObjectCodec<Contact, ContactBuilder> by lazy { contactCodec() }
}

internal object LicenseSerializer : ObjectCodecSerializer<License>("License", serialName("License")) {
    override val codec: ObjectCodec<License, LicenseBuilder> by lazy { licenseCodec() }
}

internal object ServerSerializer : ObjectCodecSerializer<Server>("Server", serialName("Server")) {
    override val codec: ObjectCodec<Server, ServerBuilder> by lazy { serverCodec() }
}

internal object ServerVariableSerializer : ObjectCodecSerializer<ServerVariable>(
    "ServerVariable", serialName("ServerVariable")
) {
    override val codec: ObjectCodec<ServerVariable, ServerVariableBuilder> by lazy { serverVariableCodec() }
}

internal object ComponentsSerializer : ObjectCodecSerializer<Components>(
    "Components", serialName("Components")
) {
    override val codec: ObjectCodec<Components, ComponentsBuilder> by lazy { componentsCodec() }
}

internal object TagSerializer : ObjectCodecSerializer<Tag>("Tag", serialName("Tag")) {
    override val codec: ObjectCodec<Tag, TagBuilder> by lazy { tagCodec() }
}

internal object DiscriminatorSerializer : ObjectCodecSerializer<Discriminator>(
    "Discriminator", serialName("Discriminator")
) {
    override val codec: ObjectCodec<Discriminator, DiscriminatorBuilder> by lazy { discriminatorCodec() }
}

internal object XmlSerializer : ObjectCodecSerializer<Xml>("Xml", serialName("Xml")) {
    override val codec: ObjectCodec<Xml, XmlBuilder> by lazy { xmlCodec() }
}

internal object ExternalDocumentationSerializer : ObjectCodecSerializer<ExternalDocumentation>(
    "ExternalDocumentation", serialName("ExternalDocumentation")
) {
    override val codec: ObjectCodec<ExternalDocumentation, ExternalDocumentationBuilder> by lazy {
        externalDocumentationCodec()
    }
}

internal object ReferenceSerializer : ObjectCodecSerializer<Reference>("Reference", serialName("Reference")) {
    override val codec: ObjectCodec<Reference, ReferenceBuilder> by lazy { referenceCodec() }
}

internal object PathItemSerializer : ObjectCodecSerializer<PathItem>("PathItem", serialName("PathItem")) {
    override val codec: ObjectCodec<PathItem, PathItemBuilder> by lazy { pathItemCodec() }
}

internal object OperationSerializer : ObjectCodecSerializer<Operation>("Operation", serialName("Operation")) {
    override val codec: ObjectCodec<Operation, OperationBuilder> by lazy { operationCodec() }
}

internal object ResponseSerializer : ObjectCodecSerializer<Response>("Response", serialName("Response")) {
    override val codec: ObjectCodec<Response, ResponseBuilder> by lazy { responseCodec() }
}

internal object ParameterSerializer : ObjectCodecSerializer<Parameter>("Parameter", serialName("Parameter")) {
    override val codec: ObjectCodec<Parameter, ParameterBuilder> by lazy { parameterCodec() }
}

internal object HeaderSerializer : ObjectCodecSerializer<Header>("Header", serialName("Header")) {
    override val codec: ObjectCodec<Header, HeaderBuilder> by lazy { headerCodec() }
}

internal object RequestBodySerializer : ObjectCodecSerializer<RequestBody>(
    "RequestBody", serialName("RequestBody")
) {
    override val codec: ObjectCodec<RequestBody, RequestBodyBuilder> by lazy { requestBodyCodec() }
}

internal object MediaTypeSerializer : ObjectCodecSerializer<MediaType>("MediaType", serialName("MediaType")) {
    override val codec: ObjectCodec<MediaType, MediaTypeBuilder> by lazy { mediaTypeCodec() }
}

internal object EncodingSerializer : ObjectCodecSerializer<Encoding>("Encoding", serialName("Encoding")) {
    override val codec: ObjectCodec<Encoding, EncodingBuilder> by lazy { encodingCodec() }
}

internal object ExampleSerializer : ObjectCodecSerializer<Example>("Example", serialName("Example")) {
    override val codec: ObjectCodec<Example, ExampleBuilder> by lazy { exampleCodec() }
}

internal object LinkSerializer : ObjectCodecSerializer<Link>("Link", serialName("Link")) {
    override val codec: ObjectCodec<Link, LinkBuilder> by lazy { linkCodec() }
}

internal object SecuritySchemeSerializer : ObjectCodecSerializer<SecurityScheme>(
    "SecurityScheme", serialName("SecurityScheme")
) {
    override val codec: ObjectCodec<SecurityScheme, SecuritySchemeBuilder> by lazy { securitySchemeCodec() }
}

internal object OAuthFlowsSerializer : ObjectCodecSerializer<OAuthFlows>("OAuthFlows", serialName("OAuthFlows")) {
    override val codec: ObjectCodec<OAuthFlows, OAuthFlowsBuilder> by lazy { oAuthFlowsCodec() }
}

internal object OAuthFlowSerializer : ObjectCodecSerializer<OAuthFlow>("OAuthFlow", serialName("OAuthFlow")) {
    override val codec: ObjectCodec<OAuthFlow, OAuthFlowBuilder> by lazy { oAuthFlowCodec() }
}

// the serializers of the values of the fields

private val StringListSerializer = ListSerializer(StrictStringSerializer)

private val StringMapSerializer = MapSerializer(String.serializer(), StrictStringSerializer)

private val JsonValueMapSerializer = MapSerializer(String.serializer(), JsonValueSerializer)

private val SecurityRequirementListSerializer = ListSerializer(
    MapSerializer(String.serializer(), StringListSerializer)
)

private val SchemaMapSerializer = MapSerializer(String.serializer(), Schema.serializer())

private fun <V> mapSerializerOf(serializer: KSerializer<V>) = MapSerializer(String.serializer(), serializer)

private fun <T : Referenceable<T>> referenceable(serializer: KSerializer<T>) = ReferenceableSerializer(serializer)

private fun <T : Referenceable<T>> referenceableMap(serializer: KSerializer<T>) = mapSerializerOf(referenceable(serializer))

/**
 * Either a [Reference], when the JSON object has a `$ref` field, or an object read by the [serializer].
 */
internal class ReferenceableSerializer<T : Referenceable<T>>(
    private val serializer: KSerializer<T>
) : KSerializer<Referenceable<T>> {

    @OptIn(ExperimentalSerializationApi::class)
    override val descriptor: SerialDescriptor = SerialDescriptor(
        serialName = "com.xemantic.openapi.Referenceable<${serializer.descriptor.serialName}>",
        original = JsonObject.serializer().descriptor
    )

    override fun serialize(encoder: Encoder, value: Referenceable<T>) {
        when (value) {
            is Reference -> encoder.encodeSerializableValue(ReferenceSerializer, value)
            else -> @Suppress("UNCHECKED_CAST") encoder.encodeSerializableValue(serializer, value as T)
        }
    }

    override fun deserialize(decoder: Decoder): Referenceable<T> {
        val input = decoder.asJsonDecoder()
        val element = input.decodeJsonElement()
        return if (element is JsonObject && REF in element) {
            input.json.decodeFromJsonElement(ReferenceSerializer, element)
        } else {
            input.json.decodeFromJsonElement(serializer, element)
        }
    }

}

// the objects of patterned fields

/**
 * The serializer of an object whose fields are patterned: named by the API, not by the specification,
 * like the paths of [Paths].
 *
 * A field starting with `x-` is kept in the extensions of the object,
 * and a field not matching the pattern, or whose value is not valid, in its unknown properties.
 */
internal abstract class PatternedObjectSerializer<T : Any, V : Any>(
    private val name: String
) : KSerializer<T> {

    abstract val valueSerializer: KSerializer<V>

    /**
     * What a patterned field has to be, e.g. `a path starting with '/'`.
     */
    abstract val pattern: String

    abstract fun isPatterned(field: String): Boolean

    abstract fun entries(value: T): Map<String, V>?

    abstract fun extensions(value: T): Map<String, JsonElement>?

    abstract fun unknownProperties(value: T): Map<String, JsonElement>?

    abstract fun create(
        entries: Map<String, V>?,
        extensions: Map<String, JsonElement>?,
        unknownProperties: Map<String, JsonElement>?
    ): T

    @OptIn(ExperimentalSerializationApi::class)
    override val descriptor: SerialDescriptor = SerialDescriptor(
        serialName = "com.xemantic.openapi.$name",
        original = JsonObject.serializer().descriptor
    )

    override fun serialize(encoder: Encoder, value: T) {
        val output = encoder.asJsonEncoder()
        output.encodeJsonElement(JsonObject(buildMap {
            entries(value)?.forEach { (field, entry) ->
                put(field, output.json.encodeToJsonElement(valueSerializer, entry))
            }
            // a patterned field takes precedence over an undeclared one of the same name
            extensions(value)?.forEach { (field, element) -> if (field !in this) put(field, element.keepingNumbers()) }
            unknownProperties(value)?.forEach { (field, element) -> if (field !in this) put(field, element.keepingNumbers()) }
        }))
    }

    override fun deserialize(decoder: Decoder): T {
        val input = decoder.asJsonDecoder()
        val element = input.decodeJsonElement()
        if (element !is JsonObject) throw SerializationException(
            "$name has to be a JSON object, but was: $element"
        )
        val entries = LinkedHashMap<String, V>()
        val extensions = LinkedHashMap<String, JsonElement>()
        val unknownProperties = LinkedHashMap<String, JsonElement>()
        element.forEach { (field, value) ->
            when {
                field.startsWith("x-") -> extensions[field] = value
                isPatterned(field) -> {
                    val entry = decodeOrNull(input.json, value)
                    if (entry != null) entries[field] = entry else unknownProperties[field] = value
                }
                else -> unknownProperties[field] = value
            }
        }
        return create(
            entries.ifEmpty { null },
            extensions.ifEmpty { null },
            unknownProperties.ifEmpty { null }
        )
    }

    private fun decodeOrNull(json: Json, element: JsonElement): V? = try {
        json.decodeFromJsonElement(valueSerializer, element)
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    /**
     * The reason why the [element] is not a valid value of a patterned field, or `null` if it is.
     */
    fun decodingError(json: Json, element: JsonElement): String? = try {
        val _ = json.decodeFromJsonElement(valueSerializer, element)
        null
    } catch (e: SerializationException) {
        e.message?.lineSequence()?.first() ?: "invalid value"
    } catch (e: IllegalArgumentException) {
        e.message?.lineSequence()?.first() ?: "invalid value"
    }

}

internal object PathsSerializer : PatternedObjectSerializer<Paths, PathItem>("Paths") {
    override val valueSerializer: KSerializer<PathItem> get() = PathItemSerializer
    override val pattern: String = "a path starting with '/'"
    override fun isPatterned(field: String): Boolean = field.startsWith("/")
    override fun entries(value: Paths): Map<String, PathItem>? = value.pathItems
    override fun extensions(value: Paths): Map<String, JsonElement>? = value.extensions
    override fun unknownProperties(value: Paths): Map<String, JsonElement>? = value.unknownProperties
    override fun create(
        entries: Map<String, PathItem>?,
        extensions: Map<String, JsonElement>?,
        unknownProperties: Map<String, JsonElement>?
    ): Paths = Paths {
        pathItems = entries
        this.extensions = extensions
        this.unknownProperties = unknownProperties
    }
}

internal object CallbackSerializer : PatternedObjectSerializer<Callback, PathItem>("Callback") {
    override val valueSerializer: KSerializer<PathItem> get() = PathItemSerializer
    override val pattern: String = "a runtime expression"
    // every field not starting with x- is an expression
    override fun isPatterned(field: String): Boolean = true
    override fun entries(value: Callback): Map<String, PathItem>? = value.pathItems
    override fun extensions(value: Callback): Map<String, JsonElement>? = value.extensions
    override fun unknownProperties(value: Callback): Map<String, JsonElement>? = value.unknownProperties
    override fun create(
        entries: Map<String, PathItem>?,
        extensions: Map<String, JsonElement>?,
        unknownProperties: Map<String, JsonElement>?
    ): Callback = Callback {
        pathItems = entries
        this.extensions = extensions
        this.unknownProperties = unknownProperties
    }
}

internal object ResponsesSerializer : PatternedObjectSerializer<Responses, Referenceable<Response>>("Responses") {

    private const val DEFAULT = "default"

    override val valueSerializer: KSerializer<Referenceable<Response>> by lazy { referenceable(ResponseSerializer) }

    override val pattern: String = "'default', an HTTP status code, e.g. '200', or a range of them, e.g. '4XX'"

    override fun isPatterned(field: String): Boolean = field == DEFAULT || field.isStatusCode()

    override fun entries(value: Responses): Map<String, Referenceable<Response>>? {
        val default = value.default ?: return value.statusCodes
        return buildMap {
            put(DEFAULT, default)
            value.statusCodes?.let { putAll(it) }
        }
    }

    override fun extensions(value: Responses): Map<String, JsonElement>? = value.extensions

    override fun unknownProperties(value: Responses): Map<String, JsonElement>? = value.unknownProperties

    override fun create(
        entries: Map<String, Referenceable<Response>>?,
        extensions: Map<String, JsonElement>?,
        unknownProperties: Map<String, JsonElement>?
    ): Responses = Responses {
        default = entries?.get(DEFAULT)
        statusCodes = entries?.filterKeys { it != DEFAULT }?.ifEmpty { null }
        this.extensions = extensions
        this.unknownProperties = unknownProperties
    }

    private fun String.isStatusCode(): Boolean = length == 3 && this[0] in '1'..'5' && (
        (this[1] in '0'..'9' && this[2] in '0'..'9') || (this[1] == 'X' && this[2] == 'X')
    )

}

// the codecs of the objects

private fun openApiCodec() = ObjectCodec<OpenApi, OpenApiBuilder>(
    name = "OpenApi",
    keywords = listOf(
        Keyword("openapi", StrictStringSerializer, OpenApi::openapi) { openapi = it },
        Keyword($$"$self", StrictStringSerializer, OpenApi::self) { self = it },
        Keyword("info", InfoSerializer, OpenApi::info) { info = it },
        Keyword("jsonSchemaDialect", StrictStringSerializer, OpenApi::jsonSchemaDialect) { jsonSchemaDialect = it },
        Keyword("servers", ListSerializer(ServerSerializer), OpenApi::servers) { servers = it },
        Keyword("security", SecurityRequirementListSerializer, OpenApi::security) { security = it },
        Keyword("tags", ListSerializer(TagSerializer), OpenApi::tags) { tags = it },
        Keyword("externalDocs", ExternalDocumentation.serializer(), OpenApi::externalDocs) { externalDocs = it },
        Keyword("paths", PathsSerializer, OpenApi::paths) { paths = it },
        Keyword("webhooks", mapSerializerOf(PathItemSerializer), OpenApi::webhooks) { webhooks = it },
        // components last, as they are usually the longest
        Keyword("components", ComponentsSerializer, OpenApi::components) { components = it }
    ),
    build = { block -> OpenApi(block) },
    extensions = OpenApi::extensions,
    unknownProperties = OpenApi::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun infoCodec() = ObjectCodec<Info, InfoBuilder>(
    name = "Info",
    keywords = listOf(
        Keyword("title", StrictStringSerializer, Info::title) { title = it },
        Keyword("summary", StrictStringSerializer, Info::summary) { summary = it },
        Keyword("description", StrictStringSerializer, Info::description) { description = it },
        Keyword("termsOfService", StrictStringSerializer, Info::termsOfService) { termsOfService = it },
        Keyword("contact", ContactSerializer, Info::contact) { contact = it },
        Keyword("license", LicenseSerializer, Info::license) { license = it },
        Keyword("version", StrictStringSerializer, Info::version) { version = it }
    ),
    build = { block -> Info(block) },
    extensions = Info::extensions,
    unknownProperties = Info::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun contactCodec() = ObjectCodec<Contact, ContactBuilder>(
    name = "Contact",
    keywords = listOf(
        Keyword("name", StrictStringSerializer, Contact::name) { name = it },
        Keyword("url", StrictStringSerializer, Contact::url) { url = it },
        Keyword("email", StrictStringSerializer, Contact::email) { email = it }
    ),
    build = { block -> Contact(block) },
    extensions = Contact::extensions,
    unknownProperties = Contact::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun licenseCodec() = ObjectCodec<License, LicenseBuilder>(
    name = "License",
    keywords = listOf(
        Keyword("name", StrictStringSerializer, License::name) { name = it },
        Keyword("identifier", StrictStringSerializer, License::identifier) { identifier = it },
        Keyword("url", StrictStringSerializer, License::url) { url = it }
    ),
    build = { block -> License(block) },
    extensions = License::extensions,
    unknownProperties = License::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun serverCodec() = ObjectCodec<Server, ServerBuilder>(
    name = "Server",
    keywords = listOf(
        Keyword("url", StrictStringSerializer, Server::url) { url = it },
        Keyword("description", StrictStringSerializer, Server::description) { description = it },
        Keyword("name", StrictStringSerializer, Server::name) { name = it },
        Keyword("variables", mapSerializerOf(ServerVariableSerializer), Server::variables) { variables = it }
    ),
    build = { block -> Server(block) },
    extensions = Server::extensions,
    unknownProperties = Server::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun serverVariableCodec() = ObjectCodec<ServerVariable, ServerVariableBuilder>(
    name = "ServerVariable",
    keywords = listOf(
        Keyword("enum", StringListSerializer, ServerVariable::enum) { enum = it },
        Keyword("default", StrictStringSerializer, ServerVariable::default) { default = it },
        Keyword("description", StrictStringSerializer, ServerVariable::description) { description = it }
    ),
    build = { block -> ServerVariable(block) },
    extensions = ServerVariable::extensions,
    unknownProperties = ServerVariable::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun componentsCodec() = ObjectCodec<Components, ComponentsBuilder>(
    name = "Components",
    keywords = listOf(
        Keyword("schemas", SchemaMapSerializer, Components::schemas) { schemas = it },
        Keyword("responses", referenceableMap(ResponseSerializer), Components::responses) { responses = it },
        Keyword("parameters", referenceableMap(ParameterSerializer), Components::parameters) { parameters = it },
        Keyword("examples", referenceableMap(ExampleSerializer), Components::examples) { examples = it },
        Keyword("requestBodies", referenceableMap(RequestBodySerializer), Components::requestBodies) { requestBodies = it },
        Keyword("headers", referenceableMap(HeaderSerializer), Components::headers) { headers = it },
        Keyword("securitySchemes", referenceableMap(SecuritySchemeSerializer), Components::securitySchemes) { securitySchemes = it },
        Keyword("links", referenceableMap(LinkSerializer), Components::links) { links = it },
        Keyword("callbacks", referenceableMap(CallbackSerializer), Components::callbacks) { callbacks = it },
        Keyword("pathItems", mapSerializerOf(PathItemSerializer), Components::pathItems) { pathItems = it },
        Keyword("mediaTypes", referenceableMap(MediaTypeSerializer), Components::mediaTypes) { mediaTypes = it }
    ),
    build = { block -> Components(block) },
    extensions = Components::extensions,
    unknownProperties = Components::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun discriminatorCodec() = ObjectCodec<Discriminator, DiscriminatorBuilder>(
    name = "Discriminator",
    keywords = listOf(
        Keyword("propertyName", StrictStringSerializer, Discriminator::propertyName) { propertyName = it },
        Keyword("mapping", StringMapSerializer, Discriminator::mapping) { mapping = it },
        Keyword("defaultMapping", StrictStringSerializer, Discriminator::defaultMapping) { defaultMapping = it }
    ),
    build = { block -> Discriminator(block) },
    extensions = Discriminator::extensions,
    unknownProperties = Discriminator::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun xmlCodec() = ObjectCodec<Xml, XmlBuilder>(
    name = "Xml",
    keywords = listOf(
        Keyword("name", StrictStringSerializer, Xml::name) { name = it },
        Keyword("namespace", StrictStringSerializer, Xml::namespace) { namespace = it },
        Keyword("prefix", StrictStringSerializer, Xml::prefix) { prefix = it },
        Keyword("attribute", StrictBooleanSerializer, Xml::attribute) { attribute = it },
        Keyword("wrapped", StrictBooleanSerializer, Xml::wrapped) { wrapped = it },
        Keyword("nodeType", StrictStringSerializer, Xml::nodeType) { nodeType = it }
    ),
    build = { block -> Xml(block) },
    extensions = Xml::extensions,
    unknownProperties = Xml::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun externalDocumentationCodec() = ObjectCodec<ExternalDocumentation, ExternalDocumentationBuilder>(
    name = "ExternalDocumentation",
    keywords = listOf(
        Keyword("url", StrictStringSerializer, ExternalDocumentation::url) { url = it },
        Keyword("description", StrictStringSerializer, ExternalDocumentation::description) { description = it }
    ),
    build = { block -> ExternalDocumentation(block) },
    extensions = ExternalDocumentation::extensions,
    unknownProperties = ExternalDocumentation::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun tagCodec() = ObjectCodec<Tag, TagBuilder>(
    name = "Tag",
    keywords = listOf(
        Keyword("name", StrictStringSerializer, Tag::name) { name = it },
        Keyword("summary", StrictStringSerializer, Tag::summary) { summary = it },
        Keyword("description", StrictStringSerializer, Tag::description) { description = it },
        Keyword("externalDocs", ExternalDocumentation.serializer(), Tag::externalDocs) { externalDocs = it },
        Keyword("parent", StrictStringSerializer, Tag::parent) { parent = it },
        Keyword("kind", StrictStringSerializer, Tag::kind) { kind = it }
    ),
    build = { block -> Tag(block) },
    extensions = Tag::extensions,
    unknownProperties = Tag::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun referenceCodec() = ObjectCodec<Reference, ReferenceBuilder>(
    name = "Reference",
    keywords = listOf(
        Keyword(REF, StrictStringSerializer, Reference::ref) { ref = it },
        Keyword("summary", StrictStringSerializer, Reference::summary) { summary = it },
        Keyword("description", StrictStringSerializer, Reference::description) { description = it }
    ),
    build = { block -> Reference(block) },
    extensions = Reference::extensions,
    unknownProperties = Reference::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun pathItemCodec() = ObjectCodec<PathItem, PathItemBuilder>(
    name = "PathItem",
    keywords = listOf(
        Keyword(REF, StrictStringSerializer, PathItem::ref) { ref = it },
        Keyword("summary", StrictStringSerializer, PathItem::summary) { summary = it },
        Keyword("description", StrictStringSerializer, PathItem::description) { description = it },
        Keyword("servers", ListSerializer(ServerSerializer), PathItem::servers) { servers = it },
        Keyword("parameters", ListSerializer(referenceable(ParameterSerializer)), PathItem::parameters) { parameters = it },
        Keyword("get", OperationSerializer, PathItem::get) { get = it },
        Keyword("put", OperationSerializer, PathItem::put) { put = it },
        Keyword("post", OperationSerializer, PathItem::post) { post = it },
        Keyword("delete", OperationSerializer, PathItem::delete) { delete = it },
        Keyword("options", OperationSerializer, PathItem::options) { options = it },
        Keyword("head", OperationSerializer, PathItem::head) { head = it },
        Keyword("patch", OperationSerializer, PathItem::patch) { patch = it },
        Keyword("trace", OperationSerializer, PathItem::trace) { trace = it },
        Keyword("query", OperationSerializer, PathItem::query) { query = it },
        Keyword("additionalOperations", mapSerializerOf(OperationSerializer), PathItem::additionalOperations) {
            additionalOperations = it
        }
    ),
    build = { block -> PathItem(block) },
    extensions = PathItem::extensions,
    unknownProperties = PathItem::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun operationCodec() = ObjectCodec<Operation, OperationBuilder>(
    name = "Operation",
    keywords = listOf(
        Keyword("tags", StringListSerializer, Operation::tags) { tags = it },
        Keyword("summary", StrictStringSerializer, Operation::summary) { summary = it },
        Keyword("description", StrictStringSerializer, Operation::description) { description = it },
        Keyword("externalDocs", ExternalDocumentation.serializer(), Operation::externalDocs) { externalDocs = it },
        Keyword("operationId", StrictStringSerializer, Operation::operationId) { operationId = it },
        Keyword("parameters", ListSerializer(referenceable(ParameterSerializer)), Operation::parameters) { parameters = it },
        Keyword("requestBody", referenceable(RequestBodySerializer), Operation::requestBody) { requestBody = it },
        Keyword("responses", ResponsesSerializer, Operation::responses) { responses = it },
        Keyword("callbacks", referenceableMap(CallbackSerializer), Operation::callbacks) { callbacks = it },
        Keyword("deprecated", StrictBooleanSerializer, Operation::deprecated) { deprecated = it },
        Keyword("security", SecurityRequirementListSerializer, Operation::security) { security = it },
        Keyword("servers", ListSerializer(ServerSerializer), Operation::servers) { servers = it }
    ),
    build = { block -> Operation(block) },
    extensions = Operation::extensions,
    unknownProperties = Operation::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun responseCodec() = ObjectCodec<Response, ResponseBuilder>(
    name = "Response",
    keywords = listOf(
        Keyword("summary", StrictStringSerializer, Response::summary) { summary = it },
        Keyword("description", StrictStringSerializer, Response::description) { description = it },
        Keyword("headers", referenceableMap(HeaderSerializer), Response::headers) { headers = it },
        Keyword("content", referenceableMap(MediaTypeSerializer), Response::content) { content = it },
        Keyword("links", referenceableMap(LinkSerializer), Response::links) { links = it }
    ),
    build = { block -> Response(block) },
    extensions = Response::extensions,
    unknownProperties = Response::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun parameterCodec() = ObjectCodec<Parameter, ParameterBuilder>(
    name = "Parameter",
    keywords = listOf(
        Keyword("name", StrictStringSerializer, Parameter::name) { name = it },
        Keyword("in", ParameterLocationSerializer, Parameter::location) { location = it },
        Keyword("description", StrictStringSerializer, Parameter::description) { description = it },
        Keyword("required", StrictBooleanSerializer, Parameter::required) { required = it },
        Keyword("deprecated", StrictBooleanSerializer, Parameter::deprecated) { deprecated = it },
        Keyword("allowEmptyValue", StrictBooleanSerializer, Parameter::allowEmptyValue) { allowEmptyValue = it },
        Keyword("style", ParameterStyleSerializer, Parameter::style) { style = it },
        Keyword("explode", StrictBooleanSerializer, Parameter::explode) { explode = it },
        Keyword("allowReserved", StrictBooleanSerializer, Parameter::allowReserved) { allowReserved = it },
        Keyword("schema", Schema.serializer(), Parameter::schema) { schema = it },
        Keyword("example", JsonValueSerializer, Parameter::example) { example = it },
        Keyword("examples", referenceableMap(ExampleSerializer), Parameter::examples) { examples = it },
        Keyword("content", referenceableMap(MediaTypeSerializer), Parameter::content) { content = it }
    ),
    build = { block -> Parameter(block) },
    extensions = Parameter::extensions,
    unknownProperties = Parameter::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun headerCodec() = ObjectCodec<Header, HeaderBuilder>(
    name = "Header",
    keywords = listOf(
        Keyword("description", StrictStringSerializer, Header::description) { description = it },
        Keyword("required", StrictBooleanSerializer, Header::required) { required = it },
        Keyword("deprecated", StrictBooleanSerializer, Header::deprecated) { deprecated = it },
        Keyword("style", ParameterStyleSerializer, Header::style) { style = it },
        Keyword("explode", StrictBooleanSerializer, Header::explode) { explode = it },
        Keyword("schema", Schema.serializer(), Header::schema) { schema = it },
        Keyword("example", JsonValueSerializer, Header::example) { example = it },
        Keyword("examples", referenceableMap(ExampleSerializer), Header::examples) { examples = it },
        Keyword("content", referenceableMap(MediaTypeSerializer), Header::content) { content = it }
    ),
    build = { block -> Header(block) },
    extensions = Header::extensions,
    unknownProperties = Header::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun requestBodyCodec() = ObjectCodec<RequestBody, RequestBodyBuilder>(
    name = "RequestBody",
    keywords = listOf(
        Keyword("description", StrictStringSerializer, RequestBody::description) { description = it },
        Keyword("content", referenceableMap(MediaTypeSerializer), RequestBody::content) { content = it },
        Keyword("required", StrictBooleanSerializer, RequestBody::required) { required = it }
    ),
    build = { block -> RequestBody(block) },
    extensions = RequestBody::extensions,
    unknownProperties = RequestBody::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun mediaTypeCodec() = ObjectCodec<MediaType, MediaTypeBuilder>(
    name = "MediaType",
    keywords = listOf(
        Keyword("schema", Schema.serializer(), MediaType::schema) { schema = it },
        Keyword("itemSchema", Schema.serializer(), MediaType::itemSchema) { itemSchema = it },
        Keyword("example", JsonValueSerializer, MediaType::example) { example = it },
        Keyword("examples", referenceableMap(ExampleSerializer), MediaType::examples) { examples = it },
        Keyword("encoding", mapSerializerOf(EncodingSerializer), MediaType::encoding) { encoding = it },
        Keyword("prefixEncoding", ListSerializer(EncodingSerializer), MediaType::prefixEncoding) { prefixEncoding = it },
        Keyword("itemEncoding", EncodingSerializer, MediaType::itemEncoding) { itemEncoding = it }
    ),
    build = { block -> MediaType(block) },
    extensions = MediaType::extensions,
    unknownProperties = MediaType::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun encodingCodec() = ObjectCodec<Encoding, EncodingBuilder>(
    name = "Encoding",
    keywords = listOf(
        Keyword("contentType", StrictStringSerializer, Encoding::contentType) { contentType = it },
        Keyword("headers", referenceableMap(HeaderSerializer), Encoding::headers) { headers = it },
        Keyword("style", ParameterStyleSerializer, Encoding::style) { style = it },
        Keyword("explode", StrictBooleanSerializer, Encoding::explode) { explode = it },
        Keyword("allowReserved", StrictBooleanSerializer, Encoding::allowReserved) { allowReserved = it },
        Keyword("encoding", mapSerializerOf(EncodingSerializer), Encoding::encoding) { encoding = it },
        Keyword("prefixEncoding", ListSerializer(EncodingSerializer), Encoding::prefixEncoding) { prefixEncoding = it },
        Keyword("itemEncoding", EncodingSerializer, Encoding::itemEncoding) { itemEncoding = it }
    ),
    build = { block -> Encoding(block) },
    extensions = Encoding::extensions,
    unknownProperties = Encoding::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun exampleCodec() = ObjectCodec<Example, ExampleBuilder>(
    name = "Example",
    keywords = listOf(
        Keyword("summary", StrictStringSerializer, Example::summary) { summary = it },
        Keyword("description", StrictStringSerializer, Example::description) { description = it },
        Keyword("dataValue", JsonValueSerializer, Example::dataValue) { dataValue = it },
        Keyword("serializedValue", StrictStringSerializer, Example::serializedValue) { serializedValue = it },
        Keyword("value", JsonValueSerializer, Example::value) { value = it },
        Keyword("externalValue", StrictStringSerializer, Example::externalValue) { externalValue = it }
    ),
    build = { block -> Example(block) },
    extensions = Example::extensions,
    unknownProperties = Example::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun linkCodec() = ObjectCodec<Link, LinkBuilder>(
    name = "Link",
    keywords = listOf(
        Keyword("operationRef", StrictStringSerializer, Link::operationRef) { operationRef = it },
        Keyword("operationId", StrictStringSerializer, Link::operationId) { operationId = it },
        Keyword("parameters", JsonValueMapSerializer, Link::parameters) { parameters = it },
        Keyword("requestBody", JsonValueSerializer, Link::requestBody) { requestBody = it },
        Keyword("description", StrictStringSerializer, Link::description) { description = it },
        Keyword("server", ServerSerializer, Link::server) { server = it }
    ),
    build = { block -> Link(block) },
    extensions = Link::extensions,
    unknownProperties = Link::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun securitySchemeCodec() = ObjectCodec<SecurityScheme, SecuritySchemeBuilder>(
    name = "SecurityScheme",
    keywords = listOf(
        Keyword("type", SecuritySchemeTypeSerializer, SecurityScheme::type) { type = it },
        Keyword("description", StrictStringSerializer, SecurityScheme::description) { description = it },
        Keyword("name", StrictStringSerializer, SecurityScheme::name) { name = it },
        Keyword("in", ParameterLocationSerializer, SecurityScheme::location) { location = it },
        Keyword("scheme", StrictStringSerializer, SecurityScheme::scheme) { scheme = it },
        Keyword("bearerFormat", StrictStringSerializer, SecurityScheme::bearerFormat) { bearerFormat = it },
        Keyword("flows", OAuthFlowsSerializer, SecurityScheme::flows) { flows = it },
        Keyword("openIdConnectUrl", StrictStringSerializer, SecurityScheme::openIdConnectUrl) { openIdConnectUrl = it },
        Keyword("oauth2MetadataUrl", StrictStringSerializer, SecurityScheme::oauth2MetadataUrl) { oauth2MetadataUrl = it },
        Keyword("deprecated", StrictBooleanSerializer, SecurityScheme::deprecated) { deprecated = it }
    ),
    build = { block -> SecurityScheme(block) },
    extensions = SecurityScheme::extensions,
    unknownProperties = SecurityScheme::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun oAuthFlowsCodec() = ObjectCodec<OAuthFlows, OAuthFlowsBuilder>(
    name = "OAuthFlows",
    keywords = listOf(
        Keyword("implicit", OAuthFlowSerializer, OAuthFlows::implicit) { implicit = it },
        Keyword("password", OAuthFlowSerializer, OAuthFlows::password) { password = it },
        Keyword("clientCredentials", OAuthFlowSerializer, OAuthFlows::clientCredentials) { clientCredentials = it },
        Keyword("authorizationCode", OAuthFlowSerializer, OAuthFlows::authorizationCode) { authorizationCode = it },
        Keyword("deviceAuthorization", OAuthFlowSerializer, OAuthFlows::deviceAuthorization) { deviceAuthorization = it }
    ),
    build = { block -> OAuthFlows(block) },
    extensions = OAuthFlows::extensions,
    unknownProperties = OAuthFlows::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private fun oAuthFlowCodec() = ObjectCodec<OAuthFlow, OAuthFlowBuilder>(
    name = "OAuthFlow",
    keywords = listOf(
        Keyword("authorizationUrl", StrictStringSerializer, OAuthFlow::authorizationUrl) { authorizationUrl = it },
        Keyword("deviceAuthorizationUrl", StrictStringSerializer, OAuthFlow::deviceAuthorizationUrl) {
            deviceAuthorizationUrl = it
        },
        Keyword("tokenUrl", StrictStringSerializer, OAuthFlow::tokenUrl) { tokenUrl = it },
        Keyword("refreshUrl", StrictStringSerializer, OAuthFlow::refreshUrl) { refreshUrl = it },
        Keyword("scopes", StringMapSerializer, OAuthFlow::scopes) { scopes = it }
    ),
    build = { block -> OAuthFlow(block) },
    extensions = OAuthFlow::extensions,
    unknownProperties = OAuthFlow::unknownProperties,
    setExtensions = { extensions = it },
    setUnknownProperties = { unknownProperties = it }
)

private val toStringJson = Json {
    prettyPrint = true
    @OptIn(ExperimentalSerializationApi::class)
    prettyPrintIndent = "  "
}

internal fun OpenApi.toJsonString(): String = toStringJson.encodeToString(OpenApiSerializer, this)
