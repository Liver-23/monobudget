package io.github.smaugfm.monobudget.ynab

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.io.path.writeText

class JacksonFileYnabWatcherStateRepositoryTest {
    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `load returns null for empty file`() =
        runBlocking {
            val path = tempDir.resolve("ynab-watcher-state.json")
            path.writeText("")
            val repo = JacksonFileYnabWatcherStateRepository(path)

            assertThat(repo.load("budget-id")).isNull()
        }

    @Test
    fun `save works when existing file is empty`() =
        runBlocking {
            val path = tempDir.resolve("ynab-watcher-state.json")
            path.writeText("")
            val repo = JacksonFileYnabWatcherStateRepository(path)
            val state =
                YnabWatcherState(
                    budgetId = "budget-id",
                    serverKnowledge = 1,
                    notifiedTransactionIds = setOf("tx-1"),
                )

            repo.save(state)

            assertThat(repo.load("budget-id")).isEqualTo(state)
        }
}
