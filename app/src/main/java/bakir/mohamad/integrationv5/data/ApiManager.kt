package bakir.mohamad.integrationv5.data

import android.content.Context
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

// Denna klass hanterar alla API-anrop i appen.
// Vi använder Singleton-mönstret så att vi bara har en och samma instans av ApiManager i hela appen.
// Detta gör att vi slipper skapa flera requestQueues och får bättre prestanda.
class ApiManager private constructor(context: Context) {

    // Volley RequestQueue som tar hand om att köra nätverksanropen i bakgrunden.
    private val requestQueue = Volley.newRequestQueue(context.applicationContext)

    // Nyckel för OpenWeatherMap API – används för att autentisera anrop till vädertjänsten.
    private val weatherApiKey = "a51bbdcc79c58c74f33e396023a16189"

    // Nyckel för GeoDB Cities API – används för att hämta stadssuggestions vid sökning.
    private val geoDbApiKey = "b177a60e6cmsh8e3e638bfcf7d4dp125f6djsn130a148485ef"

    companion object {
        // "instance" håller en referens till den enda ApiManager som ska användas i hela appen.
        // @Volatile gör att trådar alltid ser den senaste versionen av variabeln.
        @Volatile private var instance: ApiManager? = null

        // Här skapas eller returneras instansen.
        // synchronized ser till att endast en tråd åt gången kan skapa instansen för att undviker buggar.
        fun getInstance(context: Context) =
            instance ?: synchronized(this) {
                instance ?: ApiManager(context).also { instance = it }
            }
    }

    // Funktion för att hämta väder för en viss stad.
    // Tar emot stadens namn och två callbacks: en för lyckat svar, en för fel.
    fun fetchWeather(
        city: String,
        onSuccess: (JSONObject) -> Unit,   // vad vi gör om vi får tillbaka ett korrekt svar
        onError: (Exception) -> Unit       // vad vi gör om något går fel
    ) {
        // Bygger URL för OpenWeatherMap – inkluderar stad, API-nyckel, enhet (metric) och språk (svenska).
        val url =
            "https://api.openweathermap.org/data/2.5/weather?q=$city&appid=$weatherApiKey&units=metric&lang=se"

        // JsonObjectRequest används för att göra GET-anropet och ta emot JSON tillbaka.
        val jsonRequest = JsonObjectRequest(
            Request.Method.GET, url, null,
            { response -> onSuccess(response) }, // skickar vidare svaret till onSuccess
            { error -> onError(error) }          // skickar felmeddelande till onError
        )

        // Lägger till anropet i Volley-kön → Volley sköter att exekvera det i bakgrunden.
        requestQueue.add(jsonRequest)
    }

    // Funktion för att hämta stadssuggestions från GeoDB Cities API.
    // Används när man börjar skriva i sökrutan för att få upp matchande städer.
    fun fetchCitySuggestions(
        query: String,
        onSuccess: (List<String>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        // URL för att hämta städer som börjar på det som användaren skrivit (namePrefix).
        val url = "https://wft-geo-db.p.rapidapi.com/v1/geo/cities?namePrefix=$query"

        // Vi gör en JsonObjectRequest, men här override vi getHeaders() för att lägga till API-nyckeln.
        val jsonRequest = object : JsonObjectRequest(Request.Method.GET, url, null,
            { response ->
                // Vi gör en lista för att samla in alla stadnamn.
                val cities = mutableListOf<String>()
                val data = response.getJSONArray("data")

                // Loopar igenom JSON-arrayen och hämtar ut stadens namn.
                for (i in 0 until data.length()) {
                    val cityObj = data.getJSONObject(i)
                    cities.add(cityObj.getString("name"))
                }

                // Skickar tillbaka listan till onSuccess så UI:t kan uppdateras.
                onSuccess(cities)
            },
            { error -> onError(error) }) {

            // Lägger till headers som krävs av GeoDB API (nyckel + host).
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["X-RapidAPI-Key"] = geoDbApiKey
                headers["X-RapidAPI-Host"] = "wft-geo-db.p.rapidapi.com"
                return headers
            }
        }

        // Skickar requesten till Volley-kön för att köras.
        requestQueue.add(jsonRequest)
    }
}
