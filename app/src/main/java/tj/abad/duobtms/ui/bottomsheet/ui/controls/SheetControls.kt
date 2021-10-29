package tj.abad.duobtms.ui.bottomsheet.ui.controls

import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import tj.abad.duobtms.R

@Composable
fun SheetControls(
    modifier: Modifier = Modifier,
    onConnectBluetooth: () -> Unit,
    closeSheet: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = closeSheet, modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Text(text = stringResource(id = R.string.close))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Button(
            onClick = onConnectBluetooth, modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Text(text = stringResource(id = R.string.connect))
        }
    }
}