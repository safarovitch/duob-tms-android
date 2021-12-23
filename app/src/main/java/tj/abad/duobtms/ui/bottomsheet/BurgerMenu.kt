package tj.abad.duobtms.ui.bottomsheet

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import tj.abad.duobtms.R

@Composable
fun BurgerMenu(
) {
    val expanded = remember { mutableStateOf(false) }
    Column {
        Icon(
            modifier = Modifier.clickable{
                                         expanded.value = true
            },
            imageVector = Icons.Filled.Settings,
            contentDescription = stringResource(id = R.string.print_barcode),
            tint = Color.White
        )
        Box {
            Image(
                painter = painterResource(R.drawable.person_filled),
                contentDescription = "more options button",
                modifier = Modifier
                    .clickable {
                        expanded.value = true
                    }
            )
            DropdownMenu(
                expanded = expanded.value,
                onDismissRequest = { expanded.value = false },
            ) {
                DropdownMenuItem(onClick = { expanded.value = false }) {
                    Text("Delete")
                }
                DropdownMenuItem(onClick = { expanded.value = false }) {
                    Text("Save")
                }
            }
        }
    }
}