package tj.abad.duobtms.data.local.model

enum class SyncState {
    IDLE,        // No sync in progress
    SYNCING,     // Sync is in progress
    SUCCESS,     // Last sync completed successfully
    FAILED       // Last sync failed
}

