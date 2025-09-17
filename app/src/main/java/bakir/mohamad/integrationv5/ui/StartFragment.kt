package bakir.mohamad.integrationv5.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import bakir.mohamad.integrationv5.R
import bakir.mohamad.integrationv5.databinding.FragmentStartBinding

// StartFragment fungerar som appens "hem"-skärm.
// Härifrån navigerar användaren vidare till CitySearchFragment för att börja söka efter väder.
// Den är enkel, men viktig eftersom den visar att navigation via nav_graph fungerar korrekt.
class StartFragment : Fragment() {

    // ViewBinding för fragment_start.xml
    private var _binding: FragmentStartBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // ViewBinding kopplar ihop XML-layouten med Kotlin-koden.
        // Fördelen är att vi får type-safe access till UI-elementen (ingen risk att ID saknas).
        _binding = FragmentStartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // När användaren trycker på knappen navigerar vi till CitySearchFragment.
        // Detta görs via nav_graph där övergången är definierad.
        // Fördelen med Navigation Component är att backstack hanteras automatiskt → användaren kan gå tillbaka.
        binding.btnSearchCity.setOnClickListener {
            findNavController().navigate(R.id.action_startFragment_to_citySearchFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Viktigt att nollställa binding i fragment för att undvika minnesläckor.
        _binding = null
    }
}
