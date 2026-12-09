# Test corpus

Real-world specifications, which `CorpusTest` decodes, encodes back, and lints.
Each file is pinned to an exact version, so that the expectations of the test stay stable.

The `generateTestCorpus` task embeds every `.json` file here in `commonTest` as string literals,
so that the test runs on every target, including the ones without a filesystem.
A test cannot parse YAML on every target,
so `openai/openapi.json` is a one-time conversion of `openai/openapi.yaml`,
made with the node API of SnakeYAML Engine (the YAML 1.2 JSON schema):
every scalar keeps the text it is written with, and the aliases are expanded.
The YAML original stays for reference.

| Directory | Source | License |
|---|---|---|
| [openai](openai) | [openai/openai-openapi](https://github.com/openai/openai-openapi/blob/498c71ddf6f1c45b983f972ccabca795da211a3e/openapi.yaml), commit `498c71d` of the `manual_spec` branch (2025-04-29) | [MIT](openai/LICENSE) |

To add a specification, put it in a directory of its own, as JSON, together with its license,
add a row to the table above,
and a test to `CorpusTest`.
