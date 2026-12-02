package com.example.adalah.alarm

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.adalah.ui.theme.AdalahTheme

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AdalahTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primary) {
                    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text("تنبيه جلسة قضائية", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.height(16.dp))
                        Text("لديك جلسة غداً. راجع ملف القضية والمستندات المطلوبة.", color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.height(28.dp))
                        Button(onClick = { (this@AlarmActivity as Activity).finish() }) { Text("إيقاف التنبيه") }
                    }
                }
            }
        }
    }
}
