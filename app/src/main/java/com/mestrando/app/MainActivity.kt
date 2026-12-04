package com.mestrando.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mestrando.app.data.MestrandoDatabase
import com.mestrando.app.ui.MestrandoApp
import com.mestrando.app.ui.MestrandoViewModel
import com.mestrando.app.ui.MestrandoViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = MestrandoDatabase.get(applicationContext).dao()
        setContent {
            val vm: MestrandoViewModel = viewModel(factory = MestrandoViewModelFactory(dao))
            MestrandoApp(vm)
        }
    }
}