package bakir.mohamad.integrationv5.data

import android.content.Context
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.JsonObject

// CloudStoreHandler hanterar kommunikation med Firebase Realtime Database via REST API.
// Här använder vi Volley för att skicka HTTP-anrop och Gson (externt .jar-lib) för att tolka JSON.
// Klassen följer Singleton-mönstret för att vi ska ha en och samma instans i hela appen.
class CloudStoreHandler private constructor(context: Context) {

    // RequestQueue från Volley som tar hand om nätverksanropen
    private val requestQueue = Volley.newRequestQueue(context.applicationContext)

    // Bas-URL för Firebase Realtime Database (slutar på .app/)
    // OBS: Ändra <PROJECT_ID> till ditt eget projekt-ID
    private val baseUrl =
        "https://apiv5-711e2-default-rtdb.europe-west1.firebasedatabase.app/favorites"

    // Gson används för att tolka JSON-svar från databasen
    private val gson = Gson()

    companion object {
        @Volatile
        private var instance: CloudStoreHandler? = null

        // Singleton-instans för att undvika flera olika requestQueues
        fun getInstance(context: Context) =
            instance ?: synchronized(this) {
                instance ?: CloudStoreHandler(context).also { instance = it }
            }
    }

    // Funktion för att spara en ny stad i databasen
    // Firebase genererar automatiskt ett unikt ID för varje post.
    fun saveCityToCloud(
        cityName: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val url = "$baseUrl.json"

        // Body skickas som ren JSON (ej Firestore-format)
        val body = """{ "name": "$cityName" }"""

        val request = object : StringRequest(
            Method.POST,
            url,
            { onSuccess() }, // Lyckades
            { error -> onError(error) } // Fel
        ) {
            override fun getBody(): ByteArray = body.toByteArray()
            override fun getBodyContentType(): String = "application/json"
        }

        requestQueue.add(request)
    }

    // Funktion för att hämta alla sparade städer från databasen
    // Tidigare returnerade vi bara en lista med strängar, men nu använder vi en dataklass (FavoriteCity).
    fun fetchSavedCities(
        onSuccess: (List<FavoriteCity>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val url = "$baseUrl.json"

        val request = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                try {
                    // Firebase returnerar "null" om databasen är tom → returnera tom lista
                    if (response == "null") {
                        onSuccess(emptyList())
                        return@StringRequest
                    }

                    val json = gson.fromJson(response, JsonObject::class.java)
                    val cityList = mutableListOf<FavoriteCity>()

                    // Firebase Realtime DB returnerar ett objekt med ID som nycklar
                    json?.entrySet()?.forEach { entry ->
                        val cityObj = entry.value.asJsonObject
                        val name = cityObj.get("name").asString
                        val id = entry.key // dokument-ID (Firebase key)
                        cityList.add(FavoriteCity(id, name))
                    }

                    // Returnera listan (kan vara tom om inga städer finns).
                    onSuccess(cityList)
                } catch (e: Exception) {
                    onError(e)
                }
            },
            { error -> onError(error) }
        )

        requestQueue.add(request)
    }

    // Funktion för att ta bort en stad från databasen
    // Kräver dokument-ID (Firebase genererar detta när man POST:ar)
    fun removeCityFromCloud(
        documentId: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val url = "$baseUrl/$documentId.json"

        val request = StringRequest(
            Request.Method.DELETE,
            url,
            { onSuccess() }, // Borttag lyckades
            { error -> onError(error) } // Något gick fel
        )

        requestQueue.add(request)
    }
}
