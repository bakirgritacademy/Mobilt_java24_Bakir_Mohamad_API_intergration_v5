package bakir.mohamad.integrationv5.ui

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import bakir.mohamad.integrationv5.R
import bakir.mohamad.integrationv5.data.ApiManager
import bakir.mohamad.integrationv5.databinding.FragmentCitySearchBinding

// Detta fragment används för att låta användaren skriva in en stad och söka väder.
// Här integreras även GeoDB Cities API för att ge användaren stadssuggestions medan hen skriver.
// Vi använder även SharedPreferences för att minnas senast sökta stad.
class CitySearchFragment : Fragment() {

    private var _binding: FragmentCitySearchBinding? = null
    private val binding get() = _binding!!

    // Handler används tillsammans med en Runnable för att implementera "debounce".
    // Debounce = vi väntar lite tid efter att användaren slutat skriva innan vi gör API-anrop.
    // Detta sparar nätverkstrafik eftersom vi inte skickar ett request för varje knapptryck.
    private val handler = Handler(Looper.getMainLooper())
    private var searchRunnable: Runnable? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // ViewBinding: vi kopplar ihop layoutfilen fragment_city_search.xml med Kotlin-koden.
        // Binding gör att vi kan nå UI-element direkt (utan findViewById).
        _binding = FragmentCitySearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Hämtar Singleton-instansen av ApiManager.
        // Detta gör att vi återanvänder samma RequestQueue för alla API-anrop i appen.
        val apiManager = ApiManager.getInstance(requireContext())

        // SharedPreferences används för att spara små mängder data lokalt.
        // Här lagrar vi senaste sökta stad så användaren slipper skriva om den varje gång.
        val sharedPref = requireActivity().getSharedPreferences("WeatherAppPrefs", Context.MODE_PRIVATE)

        // Hämta senaste stad från SharedPreferences och fyll i textfältet automatiskt.
        val lastCity = sharedPref.getString("last_city", "")
        binding.etCity.setText(lastCity)

        // Gör om EditText till AutoCompleteTextView för att kunna visa förslag i en dropdown-lista.
        val autoComplete = binding.etCity as AutoCompleteTextView

        // Lyssnar på förändringar i sökrutan.
        autoComplete.addTextChangedListener { editable ->
            val query = editable.toString()

            // Om användaren fortsätter skriva raderar vi eventuella tidigare planerade sökningar.
            searchRunnable?.let { handler.removeCallbacks(it) }

            // Bara starta sökning om användaren skrivit minst 1 tecken.
            if (query.length >= 1) {
                searchRunnable = Runnable {
                    // Anropar GeoDB API via ApiManager för att hämta stadssuggestions.
                    apiManager.fetchCitySuggestions(
                        query,
                        onSuccess = { cities ->
                            // När vi fått en lista med städer skapar vi en adapter som visar dem i dropdown.
                            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, cities)
                            autoComplete.setAdapter(adapter)
                            autoComplete.showDropDown() // Tvinga fram listan direkt.
                        },
                        onError = {
                            // Om något går fel (t.ex. nätverksfel) visar vi ett kort meddelande till användaren.
                            Toast.makeText(context, "Fel vid stadssökning", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                // PostDelayed: vi väntar 300ms innan vi skickar API-anropet.
                // Detta är själva "debounce"-mekanismen.
                handler.postDelayed(searchRunnable!!, 300)
            }
        }

        // När användaren trycker på knappen för att visa vädret.
        binding.btnShowWeather.setOnClickListener {
            val city = binding.etCity.text.toString()

            // Om användaren inte skrivit in något visar vi en varning.
            if (city.isBlank()) {
                Toast.makeText(context, "Skriv en stad", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Spara den nya staden i SharedPreferences.
            // apply() sparar asynkront (snabbare än commit()).
            sharedPref.edit().putString("last_city", city).apply()

            // Skapa en Bundle (argument) för att skicka stadens namn vidare till nästa fragment.
            val bundle = Bundle()
            bundle.putString("city_name", city)

            // Navigera till WeatherFragment med hjälp av nav_graph.
            // Fördelen med Navigation Component är att backstack hanteras automatiskt.
            findNavController().navigate(R.id.action_citySearchFragment_to_weatherFragment, bundle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Nollställer binding för att undvika minnesläckor.
        // Detta är viktigt eftersom fragment kan återskapas många gånger under appens livscykel.
        _binding = null
    }
}
