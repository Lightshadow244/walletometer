package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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

class AddFixValueGroup : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val fixValueGroupId = intent.getLongExtra("FIX_VALUE_GROUP_ID", -1)
            val balanceId = intent.getLongExtra("BALANCE_ID", -1)

            var balance by remember { mutableStateOf<BalanceMonthly?>(BalanceMonthly(month = -1, year = -1, fixValueGroupId = -1)) }
            var dbRequestFinished by remember { mutableStateOf(false)}
            var fixValueGroup by remember {
                mutableStateOf<FixValueGroup?>(
                    FixValueGroup(-1,"")
                )

            }


            LaunchedEffect(fixValueGroupId) {
                val db =
                    Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                        .setDriver(AndroidSQLiteDriver())
                        .fallbackToDestructiveMigration()
                        .build()
                val balanceDao = db.balanceDao()

                balance = balanceDao.findBalanceById(balanceId)

                if (fixValueGroupId != (-1).toLong()) {
                    fixValueGroup = balanceDao.findFixValueGroupById(fixValueGroupId)!!
                }

                println("FixValueGroup got from db or not?")
                println(fixValueGroup)

                db.close()
                dbRequestFinished = true
            }

            if (dbRequestFinished && fixValueGroup != null){
                MyApplicationTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        ItemForm(fixValueGroup!!, balance!!)
                    }
                }
            }

        }
    }


    @Composable
    fun ItemForm(element: FixValueGroup, balance: BalanceMonthly) {
        val scope = rememberCoroutineScope()
        val context = LocalContext.current

        val name = rememberTextFieldState(initialText = element.name)

        val radioOptions = listOf("Active")
        val (selectedOption, onOptionSelected) = remember {
            mutableStateOf(
                if (balance.fixValueGroupId == element.uid) {
                    "Active"
                } else {
                    ""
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
                    .padding(16.dp)

            ) {
                Text(text = "Add new fix value group")
            }
            OutlinedTextField(
                state = name,
                label = { Text("Name *") },
                lineLimits = TextFieldLineLimits.SingleLine,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )

            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (radioOptions[0] == selectedOption),
                        onClick = { onOptionSelected(radioOptions[0]) },
                        role = Role.RadioButton
                    )
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (radioOptions[0] == selectedOption),
                    onClick = null // null recommended for accessibility with screen readers
                )
                Text(
                    text = radioOptions[0],
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            Button(
                onClick = {
                    scope.launch {
                        saveFixValueGroup(
                            element.uid,
                            name.text.toString(),
                            selectedOption == radioOptions[0],
                            balance
                        )
                    }
                    context.startActivity(Intent(context, MainActivity::class.java).apply {
                        putExtra("TARGET_VIEW", 1)
                    })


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

    suspend fun saveFixValueGroup(uid: Long, name: String, active: Boolean, balance: BalanceMonthly){
        println("save FixValueGroup")
        println(uid)
        println(name)
        println(active)
        println(balance)

        val db =
            Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                .setDriver(AndroidSQLiteDriver())
                .fallbackToDestructiveMigration()
                .build()
        val balanceDao = db.balanceDao()

        var fixValueGroup = FixValueGroup(
            name = name
        )
        var newUid: Long = 0

        if (uid != (-1).toLong()){
            fixValueGroup = FixValueGroup(
                uid = uid,
                name = name
            )
            println("update group")
            balanceDao.updateFixValueGroup(fixValueGroup)
            newUid = uid
        }else{
            println("insert new group")
            newUid = balanceDao.insertFixValueGroup(fixValueGroup)
        }





        println(newUid)

        if (active){
//            balanceDao.updateDisableFixValueGroups()
            balanceDao.updateBalanceFixGroupId(balance.uid, newUid)
            println("GroupId Updated")

        }

        db.close()
    }
}

