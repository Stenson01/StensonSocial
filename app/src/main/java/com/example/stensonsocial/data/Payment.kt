package com.example.stensonsocial.data

data class Payment (
    val userId: String = " ",
    val paymentId: String = " ",
    val amount: Double = 0.0,
    val status: String =""
)

data class AddAmountToAccount (
    val userId: String = " ",
    val addToPaymentId: String = " ",
    val amount: Double = 0.0,
    val status: String = " "
)

data class MoncashPayment (
    val userId: String = " ",
    val paymentId: String= " ",
    val amount: Double = 0.0,
    val status: String = " "

)