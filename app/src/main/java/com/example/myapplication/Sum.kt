package com.example.myapplication

class Sum(val dao: BalanceDao, var balance: BalanceMonthly, var value: Float = 0f){
    suspend fun calculate(){
        val fixValues = dao.findFixValuesByGroupId(balance.fixValueGroupId)
        fixValues.forEach { fixValue ->
            if (fixValue.value != null){
                var prefix = 1
                var dividendForMonth = 1
                if (fixValue.expense){
                    prefix = -1

                }
                when{
                    fixValue.yearly -> dividendForMonth = 12
                    fixValue.semiannual -> dividendForMonth = 2
                    fixValue.quarterly -> dividendForMonth = 4
                }
                this.value += fixValue.value * prefix / dividendForMonth
            }
        }

        val variableValues = dao.findElementsByBalanceId(balance.uid)
        variableValues.forEach { variableValue ->
            if (variableValue.value != null){
                var prefix = 1
                if (variableValue.expense){
                    prefix = -1
                }
                this.value += variableValue.value * prefix
            }

        }
    }

}