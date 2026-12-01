package io.github.smaugfm.monobudget.ynab

import io.github.smaugfm.monobudget.ynab.model.YnabTransactionDetail

object YnabWatcherNotifyFilter {
    /**
     * Returns true when a newly seen transaction should trigger a Telegram notification.
     *
     * Pending creation (YNAB:P: or manual uncleared entry) notifies once. Linked cleared imports
     * (YNAB: without P) and updates to already-notified ids are suppressed.
     */
    fun shouldSendNewNotification(
        transaction: YnabTransactionDetail,
        notifiedIds: Set<String>,
        newTransactionIds: Set<String>,
    ): Boolean {
        if (isClearedBankImport(transaction)) {
            val matchedId = transaction.matchedTransactionId
            if (matchedId != null && (matchedId in notifiedIds || matchedId in newTransactionIds)) {
                return false
            }
        }

        transaction.matchedTransactionId?.let { matchedId ->
            if (matchedId in notifiedIds) {
                return false
            }
        }

        return true
    }

    fun idsToMarkNotified(transaction: YnabTransactionDetail): Set<String> =
        buildSet {
            add(transaction.id)
            transaction.matchedTransactionId?.let { add(it) }
        }

    private fun isClearedBankImport(transaction: YnabTransactionDetail): Boolean {
        val importId = transaction.importId ?: return false
        return importId.startsWith("YNAB:") && !importId.startsWith("YNAB:P:")
    }
}
