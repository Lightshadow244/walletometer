package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime

class AddFixedElement : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)



        setContent {
            val fixValueId = intent.getIntExtra("FIX_VALUE_ID", -1)
            val fixValueGroupId = intent.getIntExtra("FIX_VALUE_GOUP_ID", -1)
            var dbRequestFinished by remember { mutableStateOf(false)}

            var fixValueEl by remember { mutableStateOf<FixValue?>(FixValue(
                uid=-1,
                valueGroupId = fixValueGroupId,
                value = 0f,
                description = "",
                notice = "",
                income = false,
                expense = true,
                monthly = true,
                quarterly = false,
                semiannual = false,
                yearly = false
            )) }

            if (fixValueId != -1){
                LaunchedEffect(fixValueId) {
                    val db =
                        Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                            .setDriver(AndroidSQLiteDriver())
                            .fallbackToDestructiveMigration()
                            .build()
                    val balanceDao = db.balanceDao()
                    fixValueEl = balanceDao.findFixValueById(fixValueId)


                    db.close()
                    dbRequestFinished = true
                }
            }

            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (fixValueId == -1){
                        ItemForm(fixValueEl!!)
                    }else{
                        if (dbRequestFinished){
                            ItemForm(fixValueEl!!)
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun ItemForm(element: FixValue) {

        val scope = rememberCoroutineScope()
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

        val notice = rememberTextFieldState(initialText = element.notice)

        val radioOptionsMonthly = listOf("Monthly", "Quarterly", "Semiannual", "Yearly")
        val (selectedOptionMonthly, onOptionSelectedMonthly) = remember {
            mutableStateOf(
                if (element.monthly){
                    "Monthly"
                }else if (element.quarterly){
                    "Quarterly"
                }else if (element.semiannual){
                    "Semiannual"
                }else{
                    "Yearly"
                }
            )
        }

        Column() {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 10.dp, vertical = 10.dp)

            ) {
                Text(text = "Add new fix value element")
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

            Column(Modifier.selectableGroup()) {
                radioOptionsMonthly.chunked(2).forEach { rowOptions ->
                    Row(Modifier.fillMaxWidth()) {
                        rowOptions.forEach { text ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .selectable(
                                        selected = (text == selectedOptionMonthly),
                                        onClick = { onOptionSelectedMonthly(text) },
                                        role = Role.RadioButton
                                    )
                                    .padding(start = 16.dp, top = 16.dp, end = 16.dp)
                                    .weight(1f),
                            ) {
                                Row(
                                    Modifier
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = (text == selectedOptionMonthly),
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
                    val descriptionString = description.text.toString()
                    if (valueFloat != null && descriptionString != ""){
                        scope.launch {

                            saveFixValueElement(
                                element.uid,
                                element.valueGroupId,
                                valueFloat,
                                descriptionString,
                                notice.text.toString(),
                                selectedOption == "Income",
                                selectedOption == "Cost",
                                selectedOptionMonthly == "Monthly",
                                selectedOptionMonthly == "Quarterly",
                                selectedOptionMonthly == "Semiannual",
                                selectedOptionMonthly == "Yearly",
                            )
                        }
                        context.startActivity(Intent(context, MainActivity::class.java).apply {
                            putExtra("TARGET_VIEW", 1)
                        })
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

    suspend fun saveFixValueElement(
        elementId: Int,
        valueGroupId: Int,
        value: Float?,
        description: String,
        notice: String,
        income: Boolean,
        expense: Boolean,
        monthly: Boolean,
        quarterly: Boolean,
        semiannual: Boolean,
        yearly: Boolean

    ) {
        val db =
            Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                .setDriver(AndroidSQLiteDriver())
                .fallbackToDestructiveMigration()
                .build()
        val balanceDao = db.balanceDao()

        if (elementId == -1){

            val fixValue = FixValue(
                valueGroupId = valueGroupId,
                value = value,
                description = description,
                notice = notice,
                income = income,
                expense = expense,
                monthly = monthly,
                quarterly = quarterly,
                semiannual = semiannual,
                yearly = yearly
            )


            balanceDao.insertFixValue(fixValue)
        }else{
            val fixValue = FixValue(
                uid = elementId,
                valueGroupId = valueGroupId,
                value = value,
                description = description,
                notice = notice,
                income = income,
                expense = expense,
                monthly = monthly,
                quarterly = quarterly,
                semiannual = semiannual,
                yearly = yearly
            )
            balanceDao.updateFixValue(fixValue)
        }

        db.close()

    }
}