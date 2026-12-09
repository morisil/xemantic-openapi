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

import com.xemantic.kotlin.test.assert
import kotlinx.serialization.json.Json
import kotlin.test.Test

/**
 * Reads the real-world specifications of the test corpus, see `src/commonTest/corpus/README.md`.
 * The corpus is embedded by the `generateTestCorpus` task, so that this test runs on every target.
 */
class CorpusTest {

    @Test
    fun `should decode the OpenAI specification losslessly`() {
        // given
        val element = Json.parseToJsonElement(readCorpus("openai/openapi.json"))

        // when
        val openApi = Json.decodeFromJsonElement(OpenApi.serializer(), element)
        val encoded = Json.encodeToJsonElement(OpenApi.serializer(), openApi)

        // then
        assert(encoded == element)
        assert(openApi.openapi == "3.0.0")
        assert(openApi.paths?.pathItems?.size == OPENAI_PATHS)
        assert(openApi.components?.schemas?.size == OPENAI_COMPONENT_SCHEMAS)
    }

    @Test
    fun `should diagnose the OpenAI specification`() {
        // given
        val openApi = Json.decodeFromString(OpenApi.serializer(), readCorpus("openai/openapi.json"))

        // when
        val diagnostics = openApi.diagnostics()

        // then
        val summary = diagnostics
            .groupingBy { "${it.kind} ${it.keyword}" }
            .eachCount()
            .entries.sortedBy { it.key }.associate { it.toPair() }
        assert(summary == OPENAI_DIAGNOSTICS)
    }

}

private const val OPENAI_PATHS = 99

private const val OPENAI_COMPONENT_SCHEMAS = 477

/**
 * What the OpenAI specification uses, which is neither JSON Schema 2020-12, nor a keyword OpenAPI adds to it — all of it in its schemas:
 * the boolean `exclusiveMinimum` of OpenAPI 3.0, the keywords of JSON Schema 2019-09, and some typos.
 * The OpenAPI objects of the specification are all recognized.
 */
private val OPENAI_DIAGNOSTICS = mapOf(
    $$"UNKNOWN_KEYWORD $recursiveAnchor" to 1,
    $$"UNKNOWN_KEYWORD $recursiveRef" to 1,
    "INVALID_VALUE exclusiveMinimum" to 5,
    "MISSPELLED_KEYWORD max_items" to 1,
    "MISSPELLED_KEYWORD min_items" to 1,
    "UNKNOWN_KEYWORD optional" to 1
)
