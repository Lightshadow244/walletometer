package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlin.time.Instant
import kotlinx.datetime.*
import kotlinx.datetime.format.*
import kotlin.time.ExperimentalTime
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign
import kotlin.time.Clock


class AddBalanceItem : ComponentActivity() {
    @OptIn(ExperimentalTime::class, ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent.getIntExtra("ELEMENT_ID", -1) == -1){
            println("Not element selected")
        }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ItemForm()
                }
            }
        }
    }

    @OptIn(ExperimentalTime::class, ExperimentalMaterial3Api::class)
    @Composable
    fun ItemForm() {
        val radioOptions = listOf("Cost", "Income")
        val (selectedOption, onOptionSelected) = remember {
            mutableStateOf(
                radioOptions[0]
            )
        }

        val value = rememberTextFieldState()
        val description = rememberTextFieldState()

        var showTimePicker by remember { mutableStateOf(false) }
        val timePickerState = rememberTimePickerState(is24Hour = true)

        var showDatePicker by remember { mutableStateOf(false) }
        val datePickerState = rememberDatePickerState()
        val selectedDate = datePickerState.selectedDateMillis?.let {
            convertMillisToDate(it)
        } ?: convertMillisToDate(Clock.System.now().toEpochMilliseconds())

        val currentTime = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
        val selectedTime =
            if (timePickerState.hour == 0 && timePickerState.minute == 0) {
                "%02d:%02d".format(currentTime.hour, currentTime.minute)
            } else {
                "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
            }

        Column() {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(MaterialTheme.colorScheme.onBackground)
                    .padding(horizontal = 10.dp, vertical = 10.dp)

            ) {
                Text(text = "Add new balance item")
            }
            // Note that Modifier.selectableGroup() is essential to ensure correct accessibility behavior
            Column(Modifier.selectableGroup()) {
                radioOptions.forEach { text ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .selectable(
                                selected = (text == selectedOption),
                                onClick = { onOptionSelected(text) },
                                role = Role.RadioButton
                            )
                            .padding(start = 16.dp, top = 16.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
//                                            .padding(horizontal = 16.dp)
                                .padding(end = 16.dp)
                        )

                        if (showDatePicker) {
                            Popup(
                                onDismissRequest = { showDatePicker = false },
                                alignment = Alignment.TopStart,
                                // Place the picker 8dp below the 64dp-tall text field.
                                offset = IntOffset(x = 0, y = with(LocalDensity.current) { 72.dp.roundToPx() })
                            ) {
                                Surface(
                                    modifier = Modifier.width(360.dp),
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shadowElevation = 6.dp
                                ) {
                                    DatePicker(
                                        state = datePickerState,
                                        title = null,
                                        headline = null,
                                        showModeToggle = false,
                                        colors = DatePickerDefaults.colors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                        )
                                    )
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
                                )
                            ) {
                                Column(){
                                    TimePicker(
                                        state = timePickerState,
                                    )
                                    Button(
                                        onClick = {showTimePicker = false}
                                    ) {
                                        Text(text = "Ok", textAlign = TextAlign.Center)
                                    }
                                }

                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                state = rememberTextFieldState(),
                label = { Text("Notice") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp)
                    .height(150.dp)
            )

            Button(
                onClick = {saveBalanceElementToDb(
                    selectedDate
                )},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                )
            ) {
                Text(text = "Save", textAlign = TextAlign.Center)
            }

        }
    }

    @OptIn(ExperimentalTime::class)
    fun convertMillisToDate(millis: Long): String {
        val formatter = LocalDate.Format {
            day()
            char('/')
            monthNumber()
            char('/')
            year()
        }
        val date = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date
        return formatter.format(date)
    }

    fun saveBalanceElementToDb(date: String) {
        val db =
            Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                .setDriver(AndroidSQLiteDriver())
                .build()
        val balanceDao = db.balanceDao()
        println(date)
    }
}