package tj.abad.duobtms.ui.bottomsheet.ui.controls

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SheetControls(
    modifier: Modifier = Modifier,
    onConnectBluetooth: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(onClick = { onConnectBluetooth() }, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Соединиться")
        }
    }
}