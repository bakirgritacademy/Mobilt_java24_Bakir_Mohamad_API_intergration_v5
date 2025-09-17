package bakir.mohamad.integrationv5.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import bakir.mohamad.integrationv5.R

// NotificationHelper är en hjälpklass (utility) för att skapa och skicka notiser.
// Den används av WeatherDetailFragment för att varna användaren vid vissa väderförhållanden.
// Exempel: Regn → "Ta med paraply", Temp < 0 → "Klä dig varmt".
object NotificationHelper {

    // ID för kanalen (alla notiser måste kopplas till en kanal i Android 8.0+).
    private const val CHANNEL_ID = "weather_channel"

    // Varje notis måste ha ett unikt ID. Vi använder en räknare som ökar varje gång en notis skickas.
    private var notificationId = 0

    // Skapa notifikationskanal (krävs för Android O och framåt).
    // En kanal används för att gruppera notiser och styra deras viktighet (ljud, vibration, popup etc.).
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Weather Notifications", // Namn som syns i systeminställningar.
                NotificationManager.IMPORTANCE_HIGH // HIGH = synlig popup (heads-up).
            ).apply {
                description = "Notiser för väderförhållanden"
            }

            // Registrerar kanalen i systemet.
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    // Skicka en notis med titel och meddelande.
    // Anropas när vissa vädervillkor är uppfyllda.
    fun sendNotification(context: Context, title: String, message: String) {
        // Bygger upp själva notisen.
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification) // En liten ikon krävs för att notisen ska visas.
            .setContentTitle(title) // Titel på notisen (ex: "WeatherApp").
            .setContentText(message) // Själva meddelandet (ex: "Det regnar i Malmö – ta med paraply").
            .setPriority(NotificationCompat.PRIORITY_HIGH) // Viktigt för att notisen ska synas tydligt.
            .setAutoCancel(true) // När användaren klickar på notisen försvinner den automatiskt.

        // Kontrollera att appen har rättighet att skicka notiser.
        // Från Android 13 måste användaren aktivt tillåta notiser.
        if (ActivityCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            // Skicka notisen via NotificationManagerCompat.
            with(NotificationManagerCompat.from(context)) {
                notify(notificationId++, builder.build())
            }
        } else {
            // Om användaren inte gett tillåtelse → visa en toast istället.
            Toast.makeText(
                context,
                "Notiser är inte tillåtna. Aktivera i inställningar.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
