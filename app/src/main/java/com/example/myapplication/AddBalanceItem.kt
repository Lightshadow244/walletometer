package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimeInputDefaults
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.getSelectedDate
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toKotlinMonth
import kotlinx.datetime.toLocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant


class AddBalanceItem : BaseActivity() {
    @OptIn(ExperimentalTime::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val elementId = intent.getLongExtra("ELEMENT_ID", -1)


        setContent {

            val today = Clock.System.now()

            var dbRequestFinished by remember { mutableStateOf(false)}

            var variableValueElement by remember { mutableStateOf<VariableValue?>(VariableValue(
                uid=-1,
                balanceMonthlyId = intent.getLongExtra("BALANCE_MONTHLY_ID", -1),
                value = 0f,
                description = "",
                notice = "",
                income = false,
                expense = true,
                date = LocalDateTime(
                    today
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                        .date,
                    today
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                        .time
                ).toJavaLocalDateTime().atZone(java.time.ZoneId.systemDefault()).toEpochSecond()
            )) }
            if (elementId != (-1).toLong()){
                LaunchedEffect(elementId) {
                    // datenbank aufruf
                    val db =
                        Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                            .setDriver(AndroidSQLiteDriver())
                            .fallbackToDestructiveMigration()
                            .build()
                    val balanceDao = db.balanceDao()
                    variableValueElement = balanceDao.findElementsById(elementId)


                    db.close()
                    dbRequestFinished = true
                }

            }


            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (elementId == (-1).toLong()){
                        ItemForm(variableValueElement!!)
                    }else{
                        if (dbRequestFinished){
                            ItemForm(variableValueElement!!)
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    @Composable
    fun ItemForm(element: VariableValue) {
        val context = LocalContext.current

        val radioOptions = listOf("Expense", "Income")
        val (selectedOption, onOptionSelected) = remember {
            mutableStateOf(
                if (element.expense){
                    "Expense"
                }else{
                    "Income"
                }
            )
        }

        val value = rememberTextFieldState(initialText =
            if (element.value != 0.0f){
                element.value.toString()
            }else{
                ""
            })
        val description = rememberTextFieldState(initialText = element.description)



        var showTimePicker by remember { mutableStateOf(false) }
        val timePickerState = rememberTimePickerState(
            is24Hour = true,
            initialHour = Instant.fromEpochSeconds(element.date).toLocalDateTime(TimeZone.currentSystemDefault()).hour,
            initialMinute = Instant.fromEpochSeconds(element.date).toLocalDateTime(TimeZone.currentSystemDefault()).minute
        )

        var showDatePicker by remember { mutableStateOf(false) }
        val datePickerState = rememberDatePickerState(
            initialSelectedDate = Instant.fromEpochSeconds(element.date).toLocalDateTime(TimeZone.currentSystemDefault()).date.toJavaLocalDate()
        )

        val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")

        val selectedDate = datePickerState.getSelectedDate()?.format(dateFormat).toString()
        val selectedTime =
            "${timePickerState.hour.toString().padStart(2, '0')}:${timePickerState.minute.toString().padStart(2, '0')}"

        val notice = rememberTextFieldState(initialText = element.notice)

        val scope = rememberCoroutineScope()

        Column() {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 10.dp, vertical = 10.dp)

            ) {
                Text(text = "Add new variable value")
            }
            Row(Modifier.selectableGroup()) {
                radioOptions.forEach { text ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .selectable(
                                selected = (text == selectedOption),
                                onClick = { onOptionSelected(text) },
                                role = Role.RadioButton
                            )
                            .padding(start = 16.dp, top = 16.dp, end = 16.dp)
                            .weight(1f),
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            RadioButton(
                                selected = (text == selectedOption),
                                onClick = null // null recommended for accessibility with screen readers
                            )
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(start = 16.dp)
                            )
                        }

                    }
                }
            }
            OutlinedTextField(
                state = value,
                label = { Text("Value *") },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )
            OutlinedTextField(
                state = description,
                label = { Text("Description *") },
                lineLimits = TextFieldLineLimits.SingleLine,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
            ){
                Column(modifier = Modifier.weight(1f),) {


                    Box {
                        OutlinedTextField(
                            value = selectedDate,
                            onValueChange = { },
                            label = { Text("Date") },
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { showDatePicker = !showDatePicker }) {
                                    Icon(
                                        painter = rememberVectorPainter(Icons.Default.DateRange),
                                        contentDescription = "Select date"
                                    )
                                }
                            },
                            modifier = Modifier
                                .width(360.dp)
                                .height(64.dp)
                                .padding(end = 16.dp)
                        )

                        if (showDatePicker) {
                            Popup(
                                onDismissRequest = { showDatePicker = false },
                                alignment = Alignment.TopStart,
                                offset = IntOffset(x = 0, y = with(LocalDensity.current) { 72.dp.roundToPx() }),

                            ) {
                                Surface(
                                    modifier = Modifier.width(360.dp),
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.background,
                                    shadowElevation = 6.dp
                                ) {
                                    Column() {
                                        DatePicker(
                                            state = datePickerState,
                                            title = null,
                                            headline = null,
                                            showModeToggle = false,
                                            colors = DatePickerDefaults.colors(
                                                containerColor = MaterialTheme.colorScheme.background,
                                                dayContentColor = MaterialTheme.colorScheme.primary,
                                                selectedDayContainerColor = MaterialTheme.colorScheme.surface,
                                                selectedDayContentColor = MaterialTheme.colorScheme.primary

                                            )
                                        )
                                        Row(
                                            modifier = Modifier
                                                .padding(16.dp)
                                                .fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ){
                                            Button(
                                                onClick = {showDatePicker = false},
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.surface,
                                                )
                                            ) {
                                                Text("Ok")
                                            }
                                        }

                                    }

                                }
                            }
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f)
                ){
                    Box {
                        OutlinedTextField(
                            value = selectedTime,
                            onValueChange = {},
                            label = { Text("Time") },
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { showTimePicker = !showTimePicker }) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = "Select time"
                                    )
                                }
                            },
                            modifier = Modifier
                                .width(360.dp)
                                .height(64.dp)
                        )

                        if (showTimePicker) {
                            Popup(
                                onDismissRequest = { showTimePicker = false },
                                alignment = Alignment.TopStart,
                                offset = IntOffset(
                                    x = 0,
                                    y = with(LocalDensity.current) { 72.dp.roundToPx() }
                                ),
                                properties = PopupProperties(focusable = true)
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.background,
                                    shadowElevation = 6.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        TimeInput(
                                            state = timePickerState,
                                            colors = TimeInputDefaults.colors(
                                                containerColor = MaterialTheme.colorScheme.background,
                                                timeTextFieldColors = OutlinedTextFieldDefaults.colors(
                                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                                    focusedTextColor = MaterialTheme.colorScheme.primary,
                                                    unfocusedTextColor = MaterialTheme.colorScheme.primary,
                                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                    unfocusedBorderColor = MaterialTheme.colorScheme.primary,
                                                )
                                            )
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Button(
                                                onClick = { showTimePicker = false },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.surface,
                                                )
                                            ) {
                                                Text(text = "Ok", textAlign = TextAlign.Center)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                state = notice,
                label = { Text("Notice") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp)
                    .height(150.dp)
            )

            Button(
                onClick = {
                    val valueFloat = value.text.toString().replace(",", ".").toFloatOrNull()
                    println(value.text.toString())
                    println(value.text.toString().replace(",", "."))
                    val descriptionString = description.text.toString()
                    if (valueFloat != null && descriptionString != ""){
                        scope.launch {

                            saveBalanceElementToDb(
                                element.uid,
                                valueFloat,
                                descriptionString,
                                notice.text.toString(),
                                selectedOption == "Income",
                                selectedOption == "Expense",
                                datePickerState,
                                timePickerState
                            )
                        }
                        context.startActivity(Intent(context, MainActivity::class.java))
                    }




                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                )
            ) {
                Text(text = "Save", textAlign = TextAlign.Center)
            }

        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    suspend fun saveBalanceElementToDb(
        elementId: Long,
        value: Float?,
        description: String,
        notice: String,
        income: Boolean,
        expense: Boolean,
        date: DatePickerState,
        time: TimePickerState
    ) {
        val db =
            Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                .setDriver(AndroidSQLiteDriver())
                .fallbackToDestructiveMigration()
                .build()
        val balanceDao = db.balanceDao()

        val year = date.getSelectedDate()?.year
        val month = date.getSelectedDate()?.month
        val day = date.getSelectedDate()?.dayOfMonth

        println("year")
        println(year)

        if (year != null && month != null && day != null) {
            val date = LocalDate(year, month.toKotlinMonth(), day)
            val time = LocalTime(time.hour, time.minute)

            println(LocalDateTime(date, time).toJavaLocalDateTime().atZone(java.time.ZoneId.systemDefault()).toEpochSecond())

            if (elementId == (-1).toLong()) {
                val balanceElement = VariableValue(
                    balanceMonthlyId = intent.getLongExtra("BALANCE_MONTHLY_ID", -1),
                    value = value,
                    description = description,
                    notice = notice,
                    income = income,
                    expense = expense,
//                    date = LocalDateTime(date, time).toJavaLocalDateTime().toEpochSecond(java.time.ZoneOffset.UTC)
                    date = LocalDateTime(date, time).toJavaLocalDateTime().atZone(java.time.ZoneId.systemDefault()).toEpochSecond()
                )
                println("save elementid -1")
                println(balanceElement)
                balanceDao.insertVariableValue(balanceElement)
            }else{
                val balanceElement = VariableValue(
                    uid = elementId,
                    balanceMonthlyId = intent.getLongExtra("BALANCE_MONTHLY_ID", -1),
                    value = value,
                    description = description,
                    notice = notice,
                    income = income,
                    expense = expense,
//                    date = LocalDateTime(date, time).toJavaLocalDateTime().toEpochSecond(java.time.ZoneOffset.UTC)
                    date = LocalDateTime(date, time).toJavaLocalDateTime().atZone(java.time.ZoneId.systemDefault()).toEpochSecond()
                )
                println("save elementid not -1")
                println(balanceElement)
                balanceDao.updateElement(balanceElement)
            }

        }
        db.close()
    }
}