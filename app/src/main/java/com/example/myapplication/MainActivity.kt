package com.example.myapplication


import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import java.time.LocalDateTime
import java.time.Month
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTime::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        println("Starting App")

        val db =
            Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                .setDriver(AndroidSQLiteDriver())
                .fallbackToDestructiveMigration()
                .build()
        val balanceDao = db.balanceDao()

        setContent {

            var currentBalance by remember { mutableStateOf<BalanceMonthly?>(null) }
            var balanceElementsByDay by remember {mutableStateOf<Map<String, List<VariableValue>>>(emptyMap())}
            var loading by remember { mutableStateOf(true) }

            val today = LocalDateTime.now()
            val year = today.year
            val month = today.monthValue.toShort()

            LaunchedEffect(year, month) {
                currentBalance = balanceDao.findBalanceByYearAndMonth(year, month)
                if (currentBalance == null) {
                    val balance = BalanceMonthly(
                        month = month,
                        year = year
                    )
                    balanceDao.insertBalance(balance)
                    currentBalance = balanceDao.findBalanceByYearAndMonth(year, month)
                }else{
                    val balanceElements = balanceDao.findElementsByBalanceId(currentBalance!!.uid)

                    balanceElements.forEach {
                        val dateFormat = LocalDate.Format {
                            day()
                            char('.')
                            monthNumber()
                        }
                        val dayString = Instant.fromEpochSeconds(it.date).toLocalDateTime(TimeZone.UTC).date.format(dateFormat)
                        balanceElementsByDay = balanceElementsByDay + (
                                dayString to (balanceElementsByDay[dayString].orEmpty() + it)
                                )


                    }

                }
                loading = false
                db.close()
            }



            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when {
                        loading -> CircularProgressIndicator()
                        currentBalance == null -> Text("Error no balance found for $month $year")
                        else -> BalanceMonthly(balance = currentBalance!!, balanceElementsByDay = balanceElementsByDay)
                    }
                }

            }
        }
    }
}

@Composable
fun BalanceMonthly(balance: BalanceMonthly, balanceElementsByDay: Map<String, List<VariableValue>>) {
    val monat = Month.of(balance.month.toInt()).name
    val context = LocalContext.current
    val borderColor = MaterialTheme.colorScheme.onSurface
    Box(modifier = Modifier.fillMaxSize()){
        Column{
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(MaterialTheme.colorScheme.surface)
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
                    Text(text = "764,43€", textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
            }
            LazyColumn(modifier = Modifier
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
                .fillMaxWidth()
            ) {
                balanceElementsByDay.forEach { (dayString, elements) ->
                    item(key = "header_$dayString") {
                        Text(dayString)
                    }
                    item(key = "group_$dayString") {
                        Column(
                            modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                        ) {
                            elements.forEachIndexed { index, element ->
                                Row(
                                    modifier = Modifier
//                                        .padding(16.dp)
                                        .clickable(onClick = {
                                            context.startActivity(Intent(context, AddBalanceItem::class.java).apply {
                                                putExtra("BALANCE_MONTHLY_ID", balance.uid)
                                                putExtra("ELEMENT_ID", element.uid)
                                            })
                                    }),

                                ) {
                                    Column(
                                        modifier = Modifier.weight(2f)
                                            .padding(start = 16.dp, top = 16.dp, bottom = 16.dp),
                                        horizontalAlignment = Alignment.Start
                                    ) {
                                        Text(
                                            text = element.description,
                                            textAlign = TextAlign.Start,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f)
                                            .padding(end = 16.dp, top = 16.dp, bottom = 16.dp),
                                        horizontalAlignment = Alignment.Start
                                    ) {
                                        if (element.expense){
                                            Text(
                                                text = "-${element.value.toString()}€",
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }else{
                                            Text(
                                                text = "${element.value.toString()}€",
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth(),
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }

                                    }

                                }
                                if (index < elements.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = borderColor)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(16.dp))
                    }

                }
                item {
                    Spacer(Modifier.height(100.dp))
                }
            }
        }
        Button(
            onClick = {
                context.startActivity(Intent(context, AddBalanceItem::class.java).apply {
                    putExtra("YEAR", balance.year)
                    putExtra("MONTH", balance.month)
                    putExtra("BALANCE_MONTHLY_ID", balance.uid)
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
                containerColor = MaterialTheme.colorScheme.onSurface,
            )
        ) {
            Text(text = "+", textAlign = TextAlign.Center)
        }
    }
}