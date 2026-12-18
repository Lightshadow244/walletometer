package com.example.myapplication

import java.time.LocalDateTime

//data class BalanceMonthly(
//    val month: Short,
//    val year: Int,
//    val fixBalanceValues: List<FixValue>,
//    val variableBalanceValues: List<VariableValue>,
//)

//data class FixValue(
//    val value: Float,
//    val description: String,
//    val notice: String,
//    val income: Boolean,
//    val expenses: Boolean,
//    val monthly: Boolean,
//    val quarterly: Boolean,
//    val semiannual: Boolean,
//    val yearly: Boolean,
//
//
//    )

//data class VariableValue(
//    val value: Float,
//    val description: String,
//    val notice: String,
//    val income: Boolean,
//    val expenses: Boolean,
//    val date: LocalDateTime
//)

data class BalanceElement(
    val text: String,
    val number: Int
)