package bakir.mohamad.integrationv5.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import bakir.mohamad.integrationv5.R
import bakir.mohamad.integrationv5.data.CloudStoreHandler
import bakir.mohamad.integrationv5.data.FavoriteCity
import bakir.mohamad.integrationv5.databinding.FragmentFavoriteCitiesBinding

// FavoriteCitiesFragment ansvarar för att visa en lista med användarens sparade favoritstäder.
// När man trycker på en stad navigerar vi tillbaka till WeatherFragment och visar väder för den staden.
// Listan hämtas från Firebase Realtime Database via vår CloudStoreHandler (REST API).
class FavoriteCitiesFragment : Fragment() {

    // ViewBinding för att enkelt nå alla UI-element i fragment_favorite_cities.xml
    private var _binding: FragmentFavoriteCitiesBinding? = null
    private val binding get() = _binding!!

    // Adapter för att hantera listan med favoritstäder i RecyclerView
    private lateinit var cityAdapter: FavCityAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Koppla ihop layouten med ViewBinding
        _binding = FragmentFavoriteCitiesBinding.inflate(inflater, container, false)
        return binding.root
    }

    // onViewCreated körs efter att vyn är skapad.
    // Här initierar vi RecyclerView, adapter och hämtar favoritstäder från databasen.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // === Initiera RecyclerView + adapter ===
        binding.rvFavoriteCities.layoutManager = LinearLayoutManager(requireContext())

        // Skapa adapter och definiera vad som händer när användaren klickar på en stad i listan.
        cityAdapter = FavCityAdapter { city ->
            // Klick på en stad → gå till WeatherFragment med stadens namn som argument
            val bundle = Bundle().apply {
                putString("city_name", city.name) // Vi skickar endast namn till WeatherFragment
            }
            findNavController().navigate(R.id.weatherFragment, bundle)
        }

        // Koppla adaptern till RecyclerView
        binding.rvFavoriteCities.adapter = cityAdapter

        // === Hämta sparade städer från Firebase via CloudStoreHandler ===
        val db = CloudStoreHandler.getInstance(requireContext())
        db.fetchSavedCities(
            onSuccess = { cities ->
                if (cities.isEmpty()) {
                    // Om inga favoriter finns → visa texten "Inga favoriter" och dölj listan
                    binding.tvNoFavorites.visibility = View.VISIBLE
                    binding.rvFavoriteCities.visibility = View.GONE
                } else {
                    // Om favoriter finns → visa listan och uppdatera adaptern
                    binding.tvNoFavorites.visibility = View.GONE
                    binding.rvFavoriteCities.visibility = View.VISIBLE
                    cityAdapter.updateCities(cities)
                }
            },
            onError = {
                // Om något går fel vid hämtning → visa felmeddelande
                Toast.makeText(requireContext(), "Kunde inte hämta favoriter", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // När vyn förstörs → nollställ binding för att undvika minnesläckor
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// === RecyclerView-adapter för att visa favoritstäder ===
// Nu använder vi FavoriteCity-objekt istället för bara String.
// Detta gör att vi även har tillgång till dokument-ID från Firebase.
class FavCityAdapter(
    private val onClick: (FavoriteCity) -> Unit // Callback när en rad i listan klickas
) : RecyclerView.Adapter<FavCityAdapter.FavCityViewHolder>() {

    // Lista med favoritstäder (uppdateras vid hämtning från databasen)
    private val cities = mutableListOf<FavoriteCity>()

    // ViewHolder för en rad i listan (en enkel text-rad i detta fall)
    class FavCityViewHolder(val view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavCityViewHolder {
        // Använder en färdig layout från Android: simple_list_item_1
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return FavCityViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavCityViewHolder, position: Int) {
        val city = cities[position]

        // Hämta TextView i raden och sätt texten till stadens namn
        val textView = holder.view.findViewById<android.widget.TextView>(android.R.id.text1)
        textView.text = city.name

        // Lägg klicklyssnare på varje rad
        textView.setOnClickListener { onClick(city) }
    }

    override fun getItemCount(): Int = cities.size

    // Uppdatera listan med nya städer och meddela adaptern att innehållet ändrats
    fun updateCities(newCities: List<FavoriteCity>) {
        cities.clear()
        cities.addAll(newCities)
        notifyDataSetChanged()
    }
}
