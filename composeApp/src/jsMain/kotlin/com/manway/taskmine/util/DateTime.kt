package com.manway.taskmine.util

import kotlin.js.Date

actual fun getCurrentTimeMillis(): Long = Date().getTime().toLong()
