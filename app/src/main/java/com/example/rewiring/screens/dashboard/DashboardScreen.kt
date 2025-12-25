package com.example.rewiring.screens.dashboard

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rewiring.domain.model.AppUsage
import com.example.rewiring.viewmodel.DashboardViewmodel
import com.google.accompanist.drawablepainter.rememberDrawablePainter

@Composable
fun DashboardScreen(
    //dependency injection
    viewmodel: DashboardViewmodel
) {

    val context = LocalContext.current

    val hasPermission = viewmodel.hasPermission.collectAsStateWithLifecycle()

    val UsageList = viewmodel.usageList.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {

        viewmodel.refreshPermission()

    }



    if (!hasPermission.value) {

//

        PermissionScreen(context)

    } else {
        LaunchedEffect(Unit) {

            viewmodel.loadUsage()
        }
    }




    UsageListScreen(UsageList.value)


}




@Composable
fun UsageListScreen(apps: List<AppUsage>) {

    Scaffold(
        topBar = {
        Text("Today's Usage", modifier = Modifier.padding(15.dp), style = MaterialTheme.typography.titleLarge )

        }
    ) {innerpadding->

        Card(modifier = Modifier.padding(innerpadding).fillMaxSize().padding(10.dp)) {

            LazyColumn(
                modifier = Modifier.padding().fillMaxSize().border(width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = MaterialTheme.shapes.medium).clip(RoundedCornerShape(5.dp))
            ) {

                items(apps){app->

                    UsageItem(app)
                }





            }
        }




    }
}

@Composable
fun UsageItem(app: AppUsage) {

    Card(modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {

        Row(modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically) {

            AppIcon(packageName = app.packageName)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = formatUsageTime(app.usageTimeMillis),
                    style = MaterialTheme.typography.bodySmall
                )
            }

        }
    }



}

private fun formatUsageTime(timeMillis: Long): String {
    val totalMinutes = timeMillis / 60000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    return if (hours > 0) {
        "${hours}h ${minutes}m"
    } else {
        "${minutes}m"
    }

}


@Composable
private  fun AppIcon(packageName: String) {
    val context = LocalContext.current

    val icon = remember(packageName) {
        try {
            context.packageManager
                .getApplicationIcon(packageName)
        } catch (e: Exception) {
            null
        }
    }

    icon?.let {
        androidx.compose.foundation.Image(
            painter = rememberDrawablePainter(it),
            contentDescription = null,
            modifier = Modifier.size(40.dp)
        )
    }}


@Composable
fun PermissionScreen(context: Context) {

    Column(modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {

        Text("Usage access is required", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "We need this permission to track how much time you spend on apps.",
            style = MaterialTheme.typography.bodyMedium
        )


        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                )
            }
        ) {
            Text("Grant Permission")
        }
    }
}