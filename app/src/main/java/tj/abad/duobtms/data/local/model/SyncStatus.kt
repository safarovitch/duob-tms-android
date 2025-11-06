package tj.abad.duobtms.data.local.model

enum class SyncStatus {
    NOT_SYNCED,    // Record has never been synced
    SYNCING,       // Currently being synced
    SYNCED,        // Successfully synced
    FAILED         // Sync failed (will retry)
}

