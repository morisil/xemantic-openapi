# xemantic-openapi

Kotlin multiplatform OpenAPI model, parser and serializer

[<img alt="Maven Central Version" src="https://img.shields.io/maven-central/v/com.xemantic.openapi/xemantic-openapi">](https://central.sonatype.com/artifact/com.xemantic.openapi/xemantic-openapi)
[<img alt="GitHub Release Date" src="https://img.shields.io/github/release-date/xemantic/xemantic-openapi">](https://github.com/xemantic/xemantic-openapi/releases)
[<img alt="license" src="https://img.shields.io/github/license/xemantic/xemantic-openapi?color=blue">](https://github.com/xemantic/xemantic-openapi/blob/main/LICENSE)

[<img alt="GitHub Actions Workflow Status" src="https://img.shields.io/github/actions/workflow/status/xemantic/xemantic-openapi/build-main.yml">](https://github.com/xemantic/xemantic-openapi/actions/workflows/build-main.yml)
[<img alt="GitHub branch check runs" src="https://img.shields.io/github/check-runs/xemantic/xemantic-openapi/main">](https://github.com/xemantic/xemantic-openapi/actions/workflows/build-main.yml)
[<img alt="GitHub commits since latest release" src="https://img.shields.io/github/commits-since/xemantic/xemantic-openapi/latest">](https://github.com/xemantic/xemantic-openapi/commits/main/)
[<img alt="GitHub last commit" src="https://img.shields.io/github/last-commit/xemantic/xemantic-openapi">](https://github.com/xemantic/xemantic-openapi/commits/main/)

[<img alt="GitHub contributors" src="https://img.shields.io/github/contributors/xemantic/xemantic-openapi">](https://github.com/xemantic/xemantic-openapi/graphs/contributors)
[<img alt="GitHub commit activity" src="https://img.shields.io/github/commit-activity/t/xemantic/xemantic-openapi">](https://github.com/xemantic/xemantic-openapi/commits/main/)
[<img alt="GitHub code size in bytes" src="https://img.shields.io/github/languages/code-size/xemantic/xemantic-openapi">]()
[<img alt="GitHub Created At" src="https://img.shields.io/github/created-at/xemantic/xemantic-openapi">](https://github.com/xemantic/xemantic-openapi/commits)
[<img alt="kotlin version" src="https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fxemantic%2Fxemantic-openapi%2Fmain%2Fgradle%2Flibs.versions.toml&query=versions.kotlin&label=kotlin">](https://kotlinlang.org/docs/releases.html)
[<img alt="discord users online" src="https://img.shields.io/discord/811561179280965673">](https://discord.gg/vQktqqN2Vn)
[![Bluesky](https://img.shields.io/badge/Bluesky-0285FF?logo=bluesky&logoColor=fff)](https://bsky.app/profile/xemantic.com)

## Why?

[xemantic-json-schema](https://github.com/xemantic/xemantic-json-schema) reads the schemas of an OpenAPI specification,
but an API is described by more than its schemas:
paths, operations, parameters, request bodies, responses, security schemes.
This library models the whole document,
reading the OpenAPI versions 3.0, 3.1 and 3.2 the same lenient and lossless way xemantic-json-schema reads a schema,
on every Kotlin Multiplatform target.

## Usage

In `build.gradle.kts` add:

```kotlin
dependencies {
    implementation("com.xemantic.openapi:xemantic-openapi:0.0.1")
}
```

It brings [xemantic-json-schema](https://github.com/xemantic/xemantic-json-schema) with it,
as the schemas of a document are its `Schema`s.

Read a specification:

```kotlin
val openApi = Json.decodeFromString<OpenApi>(specification)

openApi.paths?.pathItems?.forEach { (path, item) ->
    item.operations.forEach { (method, operation) ->
        println("$method $path: ${operation.operationId}")
    }
}
```

The model is JSON only, as kotlinx.serialization is;
to read a YAML specification, convert it into a `JsonElement` first, e.g. with a YAML parser of your platform,
and decode it with `Json.decodeFromJsonElement<OpenApi>(element)`.

Every object declares the fields of OpenAPI 3.0, 3.1 and 3.2,
e.g. the 3.2 `query` operation and `itemSchema` of a streamed media type next to the 3.0 `example`.
Where OpenAPI allows a [Reference Object](https://spec.openapis.org/oas/v3.2.0.html#reference-object),
the field is a `Referenceable`: either a `Reference`, when the JSON object has a `$ref`, or the object itself:

```kotlin
when (val response = operation.responses?.statusCodes?.get("200")) {
    is Reference -> println("defined at ${response.ref}")
    is Response -> println(response.description)
    else -> {}
}
```

The keywords OpenAPI adds to JSON Schema — `discriminator`, `xml`, `externalDocs`, and the `nullable` and `example` of OpenAPI 3.0 —
are not a part of the `JsonSchema` model, which keeps them as they were read.
This library declares them as `SchemaKeyword`s, and exposes them as extension properties of a `JsonSchema` and of its builder:

```kotlin
val pet = openApi.components?.schemas?.get("Pet") as? JsonSchema
println(pet?.discriminator?.propertyName)

val name = JsonSchema(JsonType.String) { nullable = true }
```

When diagnosing a schema on its own, pass `OpenApiVocabulary`, so that these keywords are not reported as unknown:
`schema.diagnostics(OpenApiVocabulary)`.

Reading is lenient and lossless:

* a field starting with `x-` is kept in the `extensions` of its object,
* any other unknown field, or a known one of an invalid value, is kept in the `unknownProperties` of its object,
* an object missing a field the specification requires (e.g. an `Info` without a `title`) is kept in the `unknownProperties` of its parent,
* numbers keep their exact literal, also in examples and in the schemas,

so encoding a decoded document gives back an equal JSON object.
Only a document without the `openapi` version fails to decode, as it is not an OpenAPI document — e.g. it is a Swagger 2.0 one.
To find out what was not recognized, in the document and in all its schemas, ask for the diagnostics:

```kotlin
openApi.diagnostics().forEach { println("${it.pointer}: ${it.message}") }
// e.g. /paths/~1pets/get/operationid: Unknown keyword 'operationid', did you mean 'operationId'?
```

Build a document with the DSL:

```kotlin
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
                    }
                }
            }
        )
    }
}
```

`toString()` of a document renders it as pretty-printed JSON.
The builders, factories and `copy` are generated by [xemantic-kotlin-data-api](https://github.com/xemantic/xemantic-kotlin-data-api),
so the model can gain new fields without breaking binary compatibility.

### Tested against

The [OpenAI API specification](https://github.com/openai/openai-openapi) is decoded and encoded back unchanged,
with every one of its OpenAPI objects recognized, on every target — see [the test corpus](src/commonTest/corpus/README.md).

## Development

See [DEVELOPMENT.md](DEVELOPMENT.md) for the documentation conventions,
and for maintenance notes on updating the gradle wrapper and the project dependencies.
