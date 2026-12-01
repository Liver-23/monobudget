package io.github.smaugfm.monobudget.ynab

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import io.github.smaugfm.monobudget.ynab.model.YnabCleared
import io.github.smaugfm.monobudget.ynab.model.YnabTransactionDetail
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test

class YnabWatcherNotifyFilterTest {
    @Test
    fun `notifies pending bank authorization on creation`() {
        val pending =
            transaction(
                id = "pending-id",
                importId = "YNAB:P:-54040:2026-06-21:1",
                cleared = YnabCleared.Uncleared,
                approved = false,
            )

        assertThat(
            YnabWatcherNotifyFilter.shouldSendNewNotification(
                pending,
                notifiedIds = emptySet(),
                newTransactionIds = setOf("pending-id"),
            ),
        ).isTrue()
    }

    @Test
    fun `notifies manual uncleared pending without import id`() {
        val manual =
            transaction(
                id = "manual-id",
                importId = null,
                cleared = YnabCleared.Uncleared,
                approved = false,
            )

        assertThat(
            YnabWatcherNotifyFilter.shouldSendNewNotification(
                manual,
                notifiedIds = emptySet(),
                newTransactionIds = setOf("manual-id"),
            ),
        ).isTrue()
    }

    @Test
    fun `skips cleared import when pending side already notified`() {
        val import =
            transaction(
                id = "import-id",
                importId = "YNAB:-54040:2026-06-22:1",
                matchedTransactionId = "pending-id",
                cleared = YnabCleared.Cleared,
                approved = false,
            )

        assertThat(
            YnabWatcherNotifyFilter.shouldSendNewNotification(
                import,
                notifiedIds = setOf("pending-id"),
                newTransactionIds = setOf("import-id"),
            ),
        ).isFalse()
    }

    @Test
    fun `skips cleared import when pending side is in same delta batch`() {
        val pending =
            transaction(
                id = "pending-id",
                importId = "YNAB:P:-54040:2026-06-21:1",
                matchedTransactionId = "import-id",
                cleared = YnabCleared.Uncleared,
                approved = false,
            )
        val import =
            transaction(
                id = "import-id",
                importId = "YNAB:-54040:2026-06-22:1",
                matchedTransactionId = "pending-id",
                cleared = YnabCleared.Cleared,
                approved = false,
            )
        val batchIds = setOf(pending.id, import.id)

        assertThat(
            YnabWatcherNotifyFilter.shouldSendNewNotification(
                pending,
                notifiedIds = emptySet(),
                newTransactionIds = batchIds,
            ),
        ).isTrue()
        assertThat(
            YnabWatcherNotifyFilter.shouldSendNewNotification(
                import,
                notifiedIds = emptySet(),
                newTransactionIds = batchIds,
            ),
        ).isFalse()
    }

    @Test
    fun `skips transaction matched to already notified id`() {
        val linked =
            transaction(
                id = "linked-id",
                importId = null,
                matchedTransactionId = "pending-id",
                cleared = YnabCleared.Cleared,
                approved = true,
            )

        assertThat(
            YnabWatcherNotifyFilter.shouldSendNewNotification(
                linked,
                notifiedIds = setOf("pending-id"),
                newTransactionIds = setOf("linked-id"),
            ),
        ).isFalse()
    }

    private fun transaction(
        id: String,
        importId: String?,
        matchedTransactionId: String? = null,
        cleared: YnabCleared,
        approved: Boolean,
    ) = YnabTransactionDetail(
        id = id,
        date = LocalDate(2026, 6, 21),
        amount = -54_040,
        memo = null,
        cleared = cleared,
        approved = approved,
        flagColor = null,
        accountId = "account-id",
        payeeId = null,
        categoryId = "category-id",
        transferAccountId = null,
        transferTransactionId = null,
        matchedTransactionId = matchedTransactionId,
        importId = importId,
        deleted = false,
        accountName = "BMO Credit",
        payeeName = "Famous Players",
        categoryName = "Entertainment",
        subtransactions = emptyList(),
    )
}
