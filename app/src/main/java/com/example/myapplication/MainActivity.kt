package com.example.myapplication


import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import java.time.LocalDateTime
import java.time.Month
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

open class BaseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = false
    }
}

class MainActivity : BaseActivity() {
    @OptIn(ExperimentalTime::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        println("Starting App")

        val db =
            Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                .setDriver(AndroidSQLiteDriver())
                .fallbackToDestructiveMigration()
                .build()
        val balanceDao = db.balanceDao()

        setContent {

            val targetView = intent.getIntExtra("TARGET_VIEW", 0)
            var currentView by rememberSaveable { mutableStateOf(
                value = when (targetView) {
                    0 -> { AppDestinations.START }
                    1 -> { AppDestinations.FIX }
                    2 -> { AppDestinations.OVERVIEW }
                    else -> { AppDestinations.SETTINGS }
                }
            )}

            var currentBalance by remember { mutableStateOf<BalanceMonthly?>(BalanceMonthly(month = -1, year = -1, fixValueGroupId = -1)) }
            var balanceElementsByDay by remember {mutableStateOf<Map<String, List<VariableValue>>>(emptyMap())}
            var loading by remember { mutableStateOf(true) }
            var activeFixValueGroup by remember { mutableStateOf<FixValueGroup?>(null) }
            var sum by remember { mutableStateOf(Sum(balanceDao, currentBalance!!)) }

            val today = LocalDateTime.now()
            val year = today.year
            val month = today.monthValue.toShort()

            LaunchedEffect(year, month) {

                currentBalance = balanceDao.findBalanceByYearAndMonth(year, month)
                if (currentBalance == null) {
                    println("init")

                    val fixValueGroup = FixValueGroup(
                        name = "Fix Values"
                    )
                    val fixValueGroupId = balanceDao.insertFixValueGroup(fixValueGroup)

                    println("init fixValueGroupId")
                    println(fixValueGroupId)

                    val balance = BalanceMonthly(
                        month = month,
                        year = year,
                        fixValueGroupId = fixValueGroupId
                    )
                    balanceDao.insertBalance(balance)
                    currentBalance = balanceDao.findBalanceByYearAndMonth(year, month)

                    println("init balance")
                    println(currentBalance)
                }
//                activeFixValueGroup = balanceDao.findActiveFixValueGroup()
                activeFixValueGroup = balanceDao.findFixValueGroupById(currentBalance!!.fixValueGroupId)
                println("currentBalance")
                println(currentBalance)
                println("activeFixValueGroup")
                println(activeFixValueGroup)

//                if (activeFixValueGroup == null){
//                    val fixValueGroup = FixValueGroup(
//                        name = "Fix Values"
//                    )
//                    balanceDao.insertFixValueGroup(fixValueGroup)
//                    activeFixValueGroup = balanceDao.findActiveFixValueGroup()
//                }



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

                sum.balance = currentBalance!!
                sum.calculate()

                loading = false
                db.close()
            }



            MyApplicationTheme {
                val itemColors = NavigationSuiteDefaults.itemColors(
                    navigationBarItemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.surface
                    )
                )

                NavigationSuiteScaffold(
                    navigationSuiteItems = {
                        AppDestinations.entries.forEach {
                            item(
                                icon = {
                                    Icon(
                                        it.icon,
                                        contentDescription = it.label
                                    )
                                },
                                label = { Text(it.label) },
                                selected = it == currentView,
                                onClick = { currentView = it },
                                colors = itemColors
                            )
                        }
                    },
                    navigationSuiteColors = NavigationSuiteDefaults.colors(
                        navigationBarContainerColor = MaterialTheme.colorScheme.background
                    )

                ) {
                    if (currentView == AppDestinations.START){
                        when {
                            loading -> CircularProgressIndicator()
                            else -> Start(balance = currentBalance!!, balanceElementsByDay = balanceElementsByDay, sum = sum)
                        }
                    }else if(currentView == AppDestinations.FIX){
                        when {
                            loading -> CircularProgressIndicator()
                            else -> Fix(activeFixValueGroup!!, balance = currentBalance!!)
                        }

                    }
                }

            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    START("Start", Icons.Default.Home),
    FIX("Fix", Icons.Default.Repeat),
    OVERVIEW("Overview", Icons.Default.Summarize),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
fun Start(balance: BalanceMonthly, balanceElementsByDay: Map<String, List<VariableValue>>, sum: Sum) {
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
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ){
                    Text(text = "$monat ${balance.year}", textAlign = TextAlign.Start, modifier = Modifier.padding(end = 16.dp), )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ){
                    Text(text = "${String.format("%.2f", sum.value).toDouble()}€", textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
            }

            LazyColumn(modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                .fillMaxWidth()
            ) {
                balanceElementsByDay.forEach { (dayString, elements) ->
                    item {
                        Spacer(Modifier.height(16.dp))
                    }
                    item(key = "header_$dayString") {
                        Text(dayString, modifier = Modifier.padding(bottom = 8.dp))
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

@Composable
fun Fix(fixValueGroup: FixValueGroup, balance: BalanceMonthly){

    val context = LocalContext.current

    val borderColor = MaterialTheme.colorScheme.onSurface


//    var fixValueElements = emptyArray<FixValue>()
    var fixValueElementsIncome by remember { mutableStateOf<List<FixValue>>(emptyList())}
    var fixValueElementsExpense by remember { mutableStateOf<List<FixValue>>(emptyList())}
    var dbRequestFinished by remember { mutableStateOf(false)}

    // DB Call
    LaunchedEffect(fixValueGroup) {
        val db =
            Room.databaseBuilder<AppDatabase>(context.applicationContext, "walletmeter")
                .setDriver(AndroidSQLiteDriver())
                .fallbackToDestructiveMigration()
                .build()
        val balanceDao = db.balanceDao()

        val fixValueElements = balanceDao.findFixValuesByGroupId(fixValueGroup.uid)

        fixValueElements.forEach { value ->
            if (value.income){
                fixValueElementsIncome = fixValueElementsIncome + value
            }else{
                fixValueElementsExpense = fixValueElementsExpense + value
            }
        }


        db.close()
        dbRequestFinished = true
    }


    // Content
    if (dbRequestFinished) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp)
                ) {
                    Text(text = fixValueGroup.name)
                }
                Column(
                    modifier = Modifier
                        .padding(start = 16.dp, top = 16.dp, end = 16.dp)
                ) {
                    Text(text = "Income", modifier = Modifier.padding(bottom = 8.dp))

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        fixValueElementsIncome.forEachIndexed { index, element ->
                            Row(
                                modifier = Modifier
                                    .clickable(onClick = {
                                        context.startActivity(Intent(context, AddFixElement::class.java).apply {
                                            putExtra("FIX_VALUE_ID", element.uid)
                                            putExtra("FIX_VALUE_GOUP_ID", fixValueGroup.uid)
                                        })
                                    })
                                    .padding(16.dp)

                                ) {

                                Column(
                                    modifier = Modifier.weight(2f),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = element.description,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = "${element.value.toString()}€",
                                        //                                    text = "value",
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    var text = "monthly"
                                    when{
                                        element.quarterly -> text = "quarterly"
                                        element.semiannual -> text = "semiannual"
                                        element.yearly -> text = "yearly"
                                    }
                                    Text(
                                        text = text,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            if (index < fixValueElementsIncome.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = borderColor)
                            }
                        }
                    }

                    Text(text = "Expense", modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        fixValueElementsExpense.forEachIndexed { index, element ->
                            Row(
                                modifier = Modifier
                                    //                                        .padding(16.dp)
                                    .clickable(onClick = {
                                        context.startActivity(Intent(context, AddFixElement::class.java).apply {
                                            putExtra("FIX_VALUE_ID", element.uid)
                                            putExtra("FIX_VALUE_GOUP_ID", fixValueGroup.uid)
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
                                    Text(
                                        text = "-${element.value.toString()}€",
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    var text = "monthly"
                                    when{
                                        element.quarterly -> text = "quarterly"
                                        element.semiannual -> text = "semiannual"
                                        element.yearly -> text = "yearly"
                                    }
                                    Text(
                                        text = text,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            if (index < fixValueElementsExpense.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = borderColor)
                            }
                        }
                    }
                }


            }
            Button(
                onClick = {
                    context.startActivity(Intent(context, AddFixElement::class.java).apply {
                        putExtra("FIX_VALUE_ID", -1)
                        putExtra("FIX_VALUE_GOUP_ID", fixValueGroup.uid)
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

            IconButton(
                onClick = {
                    context.startActivity(Intent(context, SwitchFixElement::class.java).apply {
                        putExtra("FIX_VALUE_GOUP_ID", fixValueGroup.uid)
                        putExtra("BALANCE_ID", balance.uid)
                    })
                },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .navigationBarsPadding()
                    .height(50.dp)
                    .width(50.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                )
            ) {
                Icon(
                    Icons.Default.Repeat,
                    "Change Fix Value",

                    tint = MaterialTheme.colorScheme.primary)
            }
        }
    }

}

fun CalculateSum():Float{
    return(0f)

}