package com.gooserelay.gooserelayvpn

import com.google.common.truth.Truth.assertThat
import com.gooserelay.gooserelayvpn.util.GooseRelayProtocol
import org.junit.Test

class GooseRelayProtocolTest {

    private val decode: (String) -> String? = { value ->
        runCatching {
            String(java.util.Base64.getDecoder().decode(value), Charsets.UTF_8)
        }.getOrNull()
    }

    private fun shareLink(json: String, prefix: String = GooseRelayProtocol.PREFIX): String =
        prefix + java.util.Base64.getEncoder()
            .encodeToString(json.toByteArray(Charsets.UTF_8))

    @Test
    fun `parse decodes valid link including uppercase prefix and whitespace`() {
        val json = """{"name":"node-a","socks_host":"1.2.3.4","script_keys":["k1"]}"""

        val lower = GooseRelayProtocol.parse(shareLink(json), decode)
        assertThat(lower).isNotNull()
        assertThat(lower!!.name).isEqualTo("node-a")
        assertThat(lower.socksHost).isEqualTo("1.2.3.4")

        val upper = GooseRelayProtocol.parse("  ${shareLink(json, "GOOSE-RELAY://")}  \n", decode)
        assertThat(upper).isNotNull()
        assertThat(upper!!.name).isEqualTo("node-a")
    }

    @Test
    fun `parse returns null for non-protocol input or invalid base64 or json`() {
        assertThat(GooseRelayProtocol.parse("https://example.com/sub", decode)).isNull()
        assertThat(GooseRelayProtocol.parse("goose-relay://!!!invalid!!!", decode)).isNull()
        assertThat(GooseRelayProtocol.parse(shareLink("not json"), decode)).isNull()
    }

    @Test
    fun `parseMultiple parses multiple goose-relay links in order`() {
        val raw = listOf(
            shareLink("""{"name":"first"}"""),
            shareLink("""{"name":"second"}"""),
            shareLink("""{"name":"third"}""")
        ).joinToString("\n")

        val profiles = GooseRelayProtocol.parseMultiple(raw, decode)
        assertThat(profiles.map { it.name }).containsExactly("first", "second", "third").inOrder()
    }

    @Test
    fun `parseMultiple ignores blank lines bom and comments`() {
        val raw = buildString {
            append("\uFEFF")
            appendLine("# hash comment")
            appendLine()
            appendLine("// slash comment")
            appendLine("; semicolon comment")
            appendLine("\uFEFF" + shareLink("""{"name":"alpha"}"""))
            appendLine("   ")
            appendLine(shareLink("""{"name":"beta"}"""))
        }

        val profiles = GooseRelayProtocol.parseMultiple(raw, decode)
        assertThat(profiles.map { it.name }).containsExactly("alpha", "beta").inOrder()
    }

    @Test
    fun `parseMultiple parses single multi-line pretty-printed json object`() {
        val pretty = """
            {
              "name": "pretty-node",
              "socks_host": "127.0.0.1",
              "socks_port": 1080
            }
        """.trimIndent()

        val profiles = GooseRelayProtocol.parseMultiple(pretty, decode)
        assertThat(profiles).hasSize(1)
        assertThat(profiles[0].name).isEqualTo("pretty-node")
        assertThat(profiles[0].socksHost).isEqualTo("127.0.0.1")
    }

    @Test
    fun `parseMultiple parses mixed goose-relay links and single-line json`() {
        val raw = buildString {
            appendLine(shareLink("""{"name":"link-node"}"""))
            appendLine("""{"name":"json-node","socks_host":"2.3.4.5"}""")
        }

        val profiles = GooseRelayProtocol.parseMultiple(raw, decode)
        assertThat(profiles.map { it.name }).containsExactly("link-node", "json-node").inOrder()
    }

    @Test
    fun `parseMultiple throws IllegalArgumentException with 1-based line number on invalid line`() {
        val raw = buildString {
            appendLine("# header comment")
            appendLine(shareLink("""{"name":"ok"}"""))
            append("not-a-valid-link")
        }

        val error = runCatching { GooseRelayProtocol.parseMultiple(raw, decode) }.exceptionOrNull()
        assertThat(error).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(error!!.message).contains("Line 3")
    }

    @Test
    fun `parseMultiple throws IllegalArgumentException when input has only comments or whitespace`() {
        val raw = "# one\n// two\n; three\n   \n"

        val error = runCatching { GooseRelayProtocol.parseMultiple(raw, decode) }.exceptionOrNull()
        assertThat(error).isInstanceOf(IllegalArgumentException::class.java)
    }
}
