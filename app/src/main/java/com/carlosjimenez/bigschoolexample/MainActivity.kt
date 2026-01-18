package com.carlosjimenez.bigschoolexample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimenez.bigschoolexample.ui.theme.BigSchoolExampleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BigSchoolExampleTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreen(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Gray)) {
        BoxExample()
        ColumnExample()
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
fun ColumnExample() {
    Column {
        Text(text = "This is a placeholder for Column Example")
        Row {
            Text(text = "Row Item 1")
            Text(text = "Row Item 2")
        }
    }

}

@Preview(showBackground = true)
@Composable
fun BoxExample() {
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .width(100.dp)
            .size(100.dp)
            .background(color = Color.Red)
    ) {
        Text(text = "Pepito")
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BigSchoolExampleTheme {
        Greeting("Android")
    }
}