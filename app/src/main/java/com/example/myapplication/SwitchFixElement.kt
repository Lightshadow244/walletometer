package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class SwitchFixElement : BaseActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)

            setContent {



                var dbRequestFinished by remember { mutableStateOf(false)}
                var activeFixValueGroup by remember {mutableStateOf(FixValueGroup(-1, ""))}
                var inactiveFixValueGroups by remember {mutableStateOf<Array<FixValueGroup>>(emptyArray())}

                val balanceId = intent.getLongExtra("BALANCE_ID", -1)
                var balanceName by remember { mutableStateOf("") }


                LaunchedEffect("fixValueId") {
                    val db =
                        Room.databaseBuilder<AppDatabase>(applicationContext, "walletmeter")
                            .setDriver(AndroidSQLiteDriver())
                            .fallbackToDestructiveMigration()
                            .build()
                    val balanceDao = db.balanceDao()

                    val fixValueGroups = balanceDao.findFixValueGroups()
                    val b = balanceDao.findBalanceById(balanceId)!!

                    fixValueGroups.forEach { group ->
                        if (b.fixValueGroupId == group.uid ){
                            activeFixValueGroup = group
                        }else{
                            inactiveFixValueGroups += group
                        }
                    }


                    balanceName = "${b.month} ${b.year}"
                    dbRequestFinished = true
                    db.close()
                }

                MyApplicationTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        if (dbRequestFinished){
                            FixValueGroupForm(activeFixValueGroup, inactiveFixValueGroups, balanceName, balanceId)
                        }
                    }
                }
            }
        }

}

@Composable
fun FixValueGroupForm(activeFixValueGroup: FixValueGroup, inactiveFixValueGroups: Array<FixValueGroup>, balanceName: String, balanceId: Long){
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Box(){
        Column() {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 10.dp, vertical = 10.dp)

            ) {
                Text(text = "Switch Fix Values for Month: $balanceName")
            }

            LazyColumn(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .fillMaxWidth()
            ) {
                item {
                    Spacer(Modifier.height(16.dp))
                }
                item {
                    Text("Active", modifier = Modifier.padding(bottom = 8.dp))
                }
                item{
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable(onClick = {
                                context.startActivity(Intent(context, AddFixValueGroup::class.java).apply {
                                    putExtra("FIX_VALUE_GOUP_ID", activeFixValueGroup.uid)
                                    putExtra("BALANCE_ID", balanceId)
                                })
                            })
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(text = activeFixValueGroup.name)
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(16.dp))
                }
                item{
                    Text("Inactive")

                }


                inactiveFixValueGroups.forEachIndexed { index, fixValueGroup ->
                    println("fix value groups")
                    println(fixValueGroup)
                    item {
                        Spacer(Modifier.height(16.dp))
                    }
                    item(key = "group_$index") {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable(onClick = {
                                    context.startActivity(Intent(context, AddFixValueGroup::class.java).apply {
                                        putExtra("FIX_VALUE_GROUP_ID", fixValueGroup.uid)
                                        putExtra("BALANCE_ID", balanceId)
                                    })
                                })
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(text = fixValueGroup.name)
                            }
                        }
                    }
                }
            }

        }
        Button(
            onClick = {
                context.startActivity(Intent(context, AddFixValueGroup::class.java).apply {
//                    putExtra("YEAR", balance.year)
                    putExtra("FIX_VALUE_GOUP_ID", -1)
                    putExtra("BALANCE_ID", balanceId)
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

//suspend fun saveFixValueGroup(){
//    println("not implemented")
//}