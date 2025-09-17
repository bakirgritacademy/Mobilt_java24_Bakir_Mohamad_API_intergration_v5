# WeatherApp – Rapport & Dokumentation

## Projektöversikt
WeatherApp är en Android-applikation byggd i **Kotlin** som använder **Navigation Component** för att hantera flera fragments.  
Applikationen hämtar väderdata från **OpenWeatherMap API** och gör det möjligt för användare att söka efter städer, visa detaljerat väder och spara favoritstäder i **Firebase Realtime Database** via **REST API** (implementerat med Volley och Gson).  

Appen är byggd för att uppfylla kraven i kursuppgiften:  
- Minst 4 fragments  
- Backstack-hantering med `nav_graph`  
- API-integration (OpenWeatherMap + Firebase)  
- Anpassad design för **portrait/landscape**  
- Notification kopplat till väderdata  
- Möjlighet att spara favoritstäder i molnet  
- Signerad APK byggd med keystore  

---

## Arkitektur & Struktur
Projektet följer **MVVM-liknande struktur** där logiken är separerad i olika klasser:

- **MainActivity**  
  Hanterar `MaterialToolbar`, nav_graph och menyalternativ.  
  Sköter även backstack och navigation till/från startfragment.  

- **Fragments**  
  - `StartFragment` → Välkomstsida med navigation vidare.  
  - `CitySearchFragment` → Sökruta där användaren anger stad.  
  - `WeatherFragment` → Visar temperatur och väderbeskrivning för vald stad.  
  - `WeatherDetailFragment` → Mer detaljer som fuktighet, vind och “feels like”.  
  - `FavoriteCitiesFragment` → Lista med favoritstäder hämtade från Firebase.  

- **Data-hantering**  
  - `ApiManager` → Sköter anrop till OpenWeatherMap (Volley).  
  - `CloudStoreHandler` → Sköter REST-anrop till Firebase (GET/POST/DELETE).  

- **UI-anpassning**  
  - Separata XML-filer i `layout` och `layout-land` för portrait & landscape.  
  - `RecyclerView` används för att visa favoritstäder dynamiskt.  

---

## Navigation
Applikationen använder **Android Navigation Component**.  
- Nav_graph innehåller alla fragments och kopplingar.  
- Backstack fungerar så att användaren kan gå tillbaka steg för steg mellan sidor.  
- Ett menyval i toolbaren gör det möjligt att gå direkt hem och rensa backstacken.  

---

## API-hantering
### OpenWeatherMap (väderdata)  
- Endpoint: `https://api.openweathermap.org/data/2.5/weather?q={city}&appid={API_KEY}&units=metric`  
- JSON-data parsas med `JSONObject`.  
- Data som visas: temperatur, väderbeskrivning, vind, fuktighet, feels_like.  

### Firebase Realtime Database (favoriter)  
- Endpoint: `https://<PROJECT_ID>.firebaseio.com/favorites.json`  
- `POST` → Lägg till stad som favorit.  
- `GET` → Hämta alla favoritstäder.  
- `DELETE` → Ta bort stad (kräver dokument-ID).  

---

## Funktioner
- **Söka stad** → Hämta väder via OpenWeatherMap.  
- **Visa väder** → Temperatur och kort beskrivning.  
- **Detaljerad vy** → Visa mer väderinfo.  
- **Favorit-knapp** → Lägg till/ta bort stad i Firebase.  
- **Favoritsida** → Lista alla favoriter med `RecyclerView`.  
- **Navigation** → Framåt/bakåt i backstack + hemknapp som rensar stacken.  
- **Notiser** → Exempelvis vid regn: “Ta med paraply”.  

---

## Design
- UI fungerar i både **portrait och landscape** tack vare `layout` och `layout-land`.  
- Enkla, tydliga vyer med Material Design-komponenter.  
- `RecyclerView` används istället för `ListView` för bättre prestanda och flexibilitet.  

---

## Tekniker & Bibliotek
- **Språk**: Kotlin  
- **UI**: XML, ViewBinding, MaterialToolbar  
- **Navigation**: Android Navigation Component, nav_graph  
- **API-anrop**: Volley  
- **JSON-parsing**: Gson + JSONObject  
- **Databas**: Firebase Realtime Database (REST API)  
- **Notiser**: NotificationHelper med NotificationChannel  

---

## Sammanfattning
WeatherApp visar hur flera viktiga tekniker kan kombineras i ett Android-projekt:  
- Navigation Component för struktur och backstack  
- Volley för nätverksanrop  
- JSON-hantering via Gson  
- Firebase som molndatabas  
- Anpassad UI för portrait/landscape  
- RecyclerView för listor  
- Notiser kopplat till API-data  

Applikationen är komplett, testad och byggd till en signerat APK som kan installeras på enheten. Filen APK finns under release mappen i projektet. 
