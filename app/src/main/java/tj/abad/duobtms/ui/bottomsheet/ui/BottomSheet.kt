package tj.abad.duobtms.ui.bottomsheet.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BottomSheet(
    topSection: @Composable () -> Unit,
    playerControls: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.85f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 36.dp)
            ) {
                topSection()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.15f)
        ) {
            Divider()
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                playerControls()
            }
        }
    }
}