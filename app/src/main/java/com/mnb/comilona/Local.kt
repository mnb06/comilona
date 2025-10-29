package com.mnb.comilona

import android.R

data class Local(
    val name: String = "", // Default value
    val dir: String = "", // Default value
    val contact: String = "", // Default value
    val contactType: String = "", // Default value
    val open: Int = 2500, // Default value
    val close: Int = 2500,// Default value
    val firstDay: Int = 0,
    val lastDay: Int = 8
)