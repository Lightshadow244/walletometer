package com.example.myapplication


import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.time.LocalDateTime
import java.time.Month

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        println("Starting App")

        val db =
            Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                .setDriver(AndroidSQLiteDriver())
                .build()
        val balanceDao = db.balanceDao()

        setContent {

            var currentBalance by remember { mutableStateOf<BalanceMonthly?>(null) }
            var loading by remember { mutableStateOf(true) }

            val today = LocalDateTime.now()
            val year = today.year
            val month = today.monthValue.toShort()

            LaunchedEffect(year, month) {
                currentBalance = balanceDao.findBalanceByYearAndMonth(year, month)
                loading = false
            }

            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when {
                        loading -> CircularProgressIndicator()
                        currentBalance == null -> Text("Error no balance found for $month $year")
                        else -> BalanceMonthly(balance = currentBalance!!)
                    }
                }

            }
        }
    }
}

@Composable
fun BalanceMonthly(balance: BalanceMonthly) {
    val monat = Month.of(balance.month.toInt()).name
    val context = LocalContext.current
    Box(modifier = Modifier.fillMaxSize()){
        Column{
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(MaterialTheme.colorScheme.onBackground)
                    .padding(horizontal = 10.dp, vertical = 10.dp)

            ) {

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ){
                    Text(text = "$monat ${balance.year}", textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth(), )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ){
                    Text(text = "764,43€", textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.secondary)
                }

            }

            Column() {
                Row(){
                    Text(text = "Zeile 1")
                }
                Row(){
                    Text(text = "Zeile 2")
                }
                Row(){
                    Text(text = "Zeile 3")
                }
                Row(){
                    Text(text = "Zeile 4")
                }
            }
        }
        Button(
            onClick = {
                context.startActivity(Intent(context, AddBalanceItem::class.java).apply {
                    putExtra("YEAR", balance.year)
                    putExtra("MONTH", balance.month)
                    putExtra("ELEMENT_ID", -1)
                })
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .navigationBarsPadding()
                .height(50.dp)
                .width(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onBackground,
            )
        ) {
            Text(text = "+", textAlign = TextAlign.Center)
        }
    }




}