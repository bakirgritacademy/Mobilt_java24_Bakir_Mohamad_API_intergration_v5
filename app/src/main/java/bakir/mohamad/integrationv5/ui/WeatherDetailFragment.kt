package bakir.mohamad.integrationv5.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import bakir.mohamad.integrationv5.databinding.FragmentWeatherDetailBinding
import bakir.mohamad.integrationv5.data.ApiManager
import bakir.mohamad.integrationv5.util.NotificationHelper
import org.json.JSONObject

// Detta fragment visar mer detaljerad väderinformation än WeatherFragment.
// Vi tar fram fuktighet, vindhastighet och "känns som"-temperatur.
// Här använder vi också NotificationHelper för att skicka notiser till användaren om vissa villkor uppfylls.
class WeatherDetailFragment : Fragment() {

    private var _binding: FragmentWeatherDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Kopplar layoutfilen fragment_weather_detail.xml via ViewBinding.
        _binding = FragmentWeatherDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    // onViewCreated körs när fragmentets UI är klart.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Hämtar staden från argumenten (bundle).
        // Om inget skickats används "Stockholm" som fallback.
        val city = arguments?.getString("city_name") ?: "Stockholm"
        binding.tvCityDetail.text = "Detaljer för $city"

        // Hämtar instans av ApiManager för att göra API-anrop.
        val apiManager = ApiManager.getInstance(requireContext())

        // Hämtar väderdata på nytt, men denna gång använder vi en mer detaljerad parsingfunktion.
        apiManager.fetchWeather(
            city,
            onSuccess = { response -> parseDetailData(response, city) },
            onError = {
                Toast.makeText(context, "Fel vid hämtning av detaljer", Toast.LENGTH_LONG).show()
            }
        )
    }

    // parseDetailData tolkar JSON och visar mer avancerad data i UI:t.
    // Vi plockar ut fuktighet, feels_like och vindhastighet.
    // Här implementerar vi också logik för att skicka notiser vid vissa väderförhållanden.
    private fun parseDetailData(response: JSONObject, city: String) {
        val main = response.getJSONObject("main")
        val wind = response.getJSONObject("wind")

        val humidity = main.getInt("humidity")
        val feelsLike = main.getDouble("feels_like")
        val windSpeed = wind.getDouble("speed")

        // Visar värden i UI.
        binding.tvHumidity.text = "Fuktighet: $humidity%"
        binding.tvFeelsLike.text = "Känns som: $feelsLike°C"
        binding.tvWind.text = "Vind: $windSpeed m/s"

        // Hämtar väderbeskrivning (t.ex. Rain, Clouds, Snow).
        val weatherArray = response.getJSONArray("weather")
        val description = weatherArray.getJSONObject(0).getString("main")

        // Bestämmer om vi ska skicka en notis.
        var message = ""
        if (description.lowercase() == "rain") {
            message = "Det regnar i $city – ta med paraply!"
        } else if (main.getDouble("temp") < 0) {
            message = "Det är kallt i $city – klä dig varmt!"
        }

        // Om message inte är tomt → skicka notis via NotificationHelper.
        if (message.isNotEmpty()) {
            NotificationHelper.sendNotification(requireContext(), "WeatherApp", message)
        }
    }

    // Städar binding för att undvika minnesläckor.
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
