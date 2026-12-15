package com.grw.split_account

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.ArrowForwardIos
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.grw.split_account.ui.theme.SplitAccountTheme
import kotlin.math.round


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SplitAccountTheme(){
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { },
                )
                { padding -> MenuOption(modifier = Modifier
                    .fillMaxSize()
                    .padding(padding))

                }
            }
        }
    }
}


@Composable
fun MenuOption(modifier: Modifier){
    Surface(

        modifier= modifier,
        shape = MaterialTheme.shapes.large,
                border = BorderStroke(
                width = 1.5.dp,
        color = MaterialTheme.colorScheme.outline
    )
    ) {
        Row(
        ) {
            Column(

            ) {
                Text(
                    text = "Cadastro de Pessoas",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Adicionar ou conferir participantes",
                    style = MaterialTheme.typography.bodyMedium
                )

            }
            Icon(
                imageVector = Icons.Outlined.ArrowForwardIos,
                contentDescription = "Localized description"

            )


        }
    }
}



@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {

}