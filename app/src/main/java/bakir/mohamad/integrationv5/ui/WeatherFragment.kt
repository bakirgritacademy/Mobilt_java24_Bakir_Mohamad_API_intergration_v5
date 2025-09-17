package bakir.mohamad.integrationv5.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import bakir.mohamad.integrationv5.R
import bakir.mohamad.integrationv5.data.ApiManager
import bakir.mohamad.integrationv5.data.CloudStoreHandler
import bakir.mohamad.integrationv5.data.FavoriteCity
import bakir.mohamad.integrationv5.databinding.FragmentWeatherBinding
import org.json.JSONObject

// Detta fragment ansvarar för att visa översiktligt väder för en vald stad.
// Här visar vi t.ex. temperatur och en kort väderbeskrivning.
// Det fungerar som "mellannivån": från stadssökning (CitySearchFragment) till detaljer (WeatherDetailFragment).
// Här har vi även lagt till funktionalitet för att hantera favoritstäder via Firestore REST API.
class WeatherFragment : Fragment() {

    // ViewBinding gör att vi kan nå våra UI-element direkt via binding-objektet.
    private var _binding: FragmentWeatherBinding? = null
    private val binding get() = _binding!!

    // Namnet på den stad vi just nu visar väder för.
    private lateinit var currentCity: String

    // Flagga som håller reda på om den aktuella staden är sparad som favorit eller inte.
    private var isFavoriteCity = false

    // Håller koll på dokument-ID om staden redan finns sparad i Firebase (krävs för att kunna ta bort den).
    private var favoriteCityId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Kopplar layouten fragment_weather.xml till detta fragment med hjälp av ViewBinding.
        _binding = FragmentWeatherBinding.inflate(inflater, container, false)
        return binding.root
    }

    // onViewCreated körs efter att vyn är skapad och här initierar vi logiken.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Hämtar instansen av vår ApiManager (Singleton).
        val apiManager = ApiManager.getInstance(requireContext())

        // Hämtar instansen av vår CloudStoreHandler (Singleton).
        // Denna används för att spara och hämta favoritstäder i Firestore.
        val cloudHandler = CloudStoreHandler.getInstance(requireContext())

        // Hämtar stadens namn från bundle (argument).
        // Om ingen stad skickats används "Stockholm" som standardvärde.
        currentCity = arguments?.getString("city_name") ?: "Stockholm"
        binding.tvCity.text = "Väder i $currentCity"

        // Gör ett API-anrop via ApiManager till OpenWeatherMap.
        // Vi skickar in två callbacks: en vid lyckat svar och en vid fel.
        apiManager.fetchWeather(
            currentCity,
            onSuccess = { response -> parseWeatherData(response) }, // JSON tolkas i egen funktion.
            onError = {
                // Vid fel loggar vi det i Logcat och visar en toast till användaren.
                Log.e("WeatherAPI", it.toString())
                Toast.makeText(context, "Kunde inte hämta väder", Toast.LENGTH_LONG).show()
            }
        )

        // När fragmentet laddas vill vi kolla om den aktuella staden redan finns sparad som favorit.
        // Om den finns → uppdatera knappen så att texten blir "Ta bort från favoriter".
        // Om den inte finns → visa "Lägg till favorit".
        cloudHandler.fetchSavedCities(
            onSuccess = { cities ->
                // Eftersom vi nu använder FavoriteCity-objekt måste vi söka efter namn.
                val match: FavoriteCity? = cities.find { it.name == currentCity }
                if (match != null) {
                    isFavoriteCity = true
                    favoriteCityId = match.id // Spara dokument-ID för borttagning
                } else {
                    isFavoriteCity = false
                    favoriteCityId = null
                }
                updateFavoriteButton()
            },
            onError = {
                Toast.makeText(requireContext(), "Kunde inte hämta favoriter", Toast.LENGTH_SHORT).show()
            }
        )

        // När användaren trycker på favorit-knappen:
        // Om staden inte är favorit → spara i Firestore.
        // Om staden redan är favorit → ta bort från Firestore med hjälp av dokument-ID.
        binding.btnToggleFavorite.setOnClickListener {
            if (isFavoriteCity) {
                // Kontrollera att vi har ett giltigt dokument-ID innan borttagning.
                val id = favoriteCityId
                if (id != null) {
                    cloudHandler.removeCityFromCloud(
                        id,
                        onSuccess = {
                            isFavoriteCity = false
                            favoriteCityId = null
                            updateFavoriteButton()
                            Toast.makeText(
                                requireContext(),
                                "$currentCity borttagen från favoriter",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onError = {
                            Toast.makeText(
                                requireContext(),
                                "Fel vid borttagning av favorit",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            } else {
                // Lägg till stad i Firestore som favorit.
                cloudHandler.saveCityToCloud(
                    currentCity,
                    onSuccess = {
                        // Uppdatera flagga + knapptext när sparande lyckas.
                        isFavoriteCity = true
                        // OBS: Vi måste egentligen hämta dokument-ID igen efter POST.
                        // Enklast just nu är att köra en ny fetchSavedCities för att få rätt ID.
                        cloudHandler.fetchSavedCities(
                            onSuccess = { cities ->
                                val match: FavoriteCity? = cities.find { it.name == currentCity }
                                favoriteCityId = match?.id
                            },
                            onError = { /* Ignorera fel här, vi har redan sparat staden */ }
                        )
                        updateFavoriteButton()
                        Toast.makeText(
                            requireContext(),
                            "$currentCity sparad som favorit",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onError = {
                        Toast.makeText(
                            requireContext(),
                            "Fel vid sparande av favorit",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }

        // När användaren trycker på knappen "Detaljer" navigerar vi till WeatherDetailFragment.
        // Här skickar vi med samma stad som argument via en Bundle.
        binding.btnDetails.setOnClickListener {
            val bundle = Bundle()
            bundle.putString("city_name", currentCity)
            findNavController().navigate(
                R.id.action_weatherFragment_to_weatherDetailFragment,
                bundle
            )
        }
    }

    // Hjälpfunktion för att uppdatera texten på favorit-knappen.
    // Texten beror på om staden redan är favorit eller inte.
    private fun updateFavoriteButton() {
        if (isFavoriteCity) {
            binding.btnToggleFavorite.text = "Ta bort från favoriter"
        } else {
            binding.btnToggleFavorite.text = "Lägg till favorit"
        }
    }

    // parseWeatherData ansvarar för att tolka JSON-svaret från OpenWeatherMap.
    // Vi plockar ut temperatur och en kort väderbeskrivning och visar det i UI:t.
    private fun parseWeatherData(response: JSONObject) {
        val main = response.getJSONObject("main") // innehåller temp, feels_like, humidity m.m.
        val weatherArray = response.getJSONArray("weather") // array med olika väderbeskrivningar.
        val weatherObj = weatherArray.getJSONObject(0) // vi tar den första (vanligtvis räcker det).

        val temp = main.getDouble("temp")
        val description = weatherObj.getString("description")

        // Uppdaterar UI med data från API:t.
        binding.tvTemp.text = "Temperatur: $temp°C"
        // Gör första bokstaven stor → mer användarvänligt.
        binding.tvDescription.text = description.replaceFirstChar { it.uppercase() }
    }

    // När vyn förstörs nollställer vi binding för att undvika minnesläckor.
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
