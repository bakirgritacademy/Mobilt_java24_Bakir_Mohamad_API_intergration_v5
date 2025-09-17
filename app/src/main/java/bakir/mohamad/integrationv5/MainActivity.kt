package bakir.mohamad.integrationv5

import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import com.google.android.material.appbar.MaterialToolbar
import bakir.mohamad.integrationv5.util.NotificationHelper

// MainActivity är "skal-aktiviteten" som laddar in och styr alla fragments.
// Här hanterar vi navigation via nav_graph, toolbar (ActionBar), menyval och notiser.
class MainActivity : AppCompatActivity() {

    // AppBarConfiguration används för att tala om för NavigationUI vilka sidor som är "top-level".
    // På en top-level destination visas hemknappen,
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Kopplar layoutfilen activity_main.xml till aktiviteten.

        // === Hämta NavController via NavHostFragment ===
        // NavHostFragment är en container i vår layout som laddar in alla fragments via nav_graph.
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // === Koppla Toolbar till vår aktivitet ===
        // Här använder vi MaterialToolbar som ersätter den klassiska ActionBar.
        // Fördelen är att vi kan placera egna knappar/ikoner i toolbaren.
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // === Definiera AppBarConfiguration ===
        // Här anger vi att startFragment är "top-level destination".
        // Det betyder att hemknappen (uppe till vänster) inte visas som "tillbaka" där,
        // utan istället visas bara vår egna menyikon (husikon i detta fall).
        appBarConfiguration = AppBarConfiguration(setOf(R.id.startFragment))

        // === Koppla ihop Toolbar och Navigation Controller ===
        // Detta gör att NavigationUI automatiskt sköter titel, backstack och hemknapp i toolbaren.
        setupActionBarWithNavController(navController, appBarConfiguration)

        // === Lyssna på klick på menyikoner i Toolbar ===
        // Vi använder setOnMenuItemClickListener för att fånga upp klick på egna actions i menyn.
        toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                // Om användaren klickar på husikonen ska vi navigera tillbaka till startFragment.
                // popBackStack används för att gå bakåt i backstack tills vi når startFragment.
                R.id.action_home -> {
                    navController.popBackStack(R.id.startFragment, false)
                    true
                }
                // Ny ikon: Favoritlista.
                // Om användaren klickar på denna ikon navigerar vi direkt till FavoriteCitiesFragment.
                R.id.action_favorites -> {
                    navController.navigate(R.id.favoriteCitiesFragment)
                    true
                }
                else -> false
            }
        }

        // === Skapa NotificationChannel (krav från Android 8.0+) ===
        // Detta måste göras innan man kan skicka notiser.
        NotificationHelper.createNotificationChannel(this)

        // === Begär tillstånd för notiser (Android 13+) ===
        // Från Android 13 krävs att användaren godkänner POST_NOTIFICATIONS.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                // Om tillstånd saknas → be användaren.
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }

    // === Hantera navigation när användaren trycker på "hem/tillbaka"-knappen i toolbaren ===
    // navigateUp använder nav_graph och backstack för att avgöra var vi ska gå tillbaka.
    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    // === Koppla ihop vår meny (top_app_bar_menu.xml) med Toolbar ===
    // Denna metod laddar in husikonen (action_home) och vår nya favoritikon (action_favorites)
    // så att de syns i Toolbar.
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.top_app_bar_menu, menu)
        return true
    }

    // === Hantera resultatet av tillståndsförfrågan för notiser ===
    // Om användaren accepterar → visa bekräftelse.
    // Om användaren nekar → visa en varning.
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001) {
            if (grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notiser aktiverade", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Notiser nekades", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
