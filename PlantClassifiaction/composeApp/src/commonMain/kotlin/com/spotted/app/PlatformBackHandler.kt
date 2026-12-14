package com.spotted.app

import androidx.compose.runtime.Composable

/** System back handling: wired up on Android, a no-op on iOS (which uses the on-screen back control). */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
