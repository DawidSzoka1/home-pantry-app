# Dokumentacja Techniczna Frontendu

## Projekt i implementacja mobilnej aplikacji do zarządzania magazynem produktów spożywczych z wykorzystaniem skanowania kodów kreskowych oraz elementów rekomendacji przepisów kulinarnych

---

## Spis treści

1. [Wprowadzenie](#1-wprowadzenie)
2. [Architektura aplikacji](#2-architektura-aplikacji)
3. [Struktura projektu](#3-struktura-projektu)
4. [Stos technologiczny](#4-stos-technologiczny)
5. [Nawigacja i ekrany](#5-nawigacja-i-ekrany)
6. [Moduły funkcjonalne](#6-moduły-funkcjonalne)
7. [Warstwa prezentacji (UI)](#7-warstwa-prezentacji-ui)
8. [Zarządzanie stanem](#8-zarządzanie-stanem)
9. [Komunikacja z API](#9-komunikacja-z-api)
10. [Bezpieczeństwo i autoryzacja](#10-bezpieczeństwo-i-autoryzacja)
11. [Skaner kodów kreskowych](#11-skaner-kodów-kreskowych)
12. [System motywów](#12-system-motywów)
13. [Walidacja formularzy](#13-walidacja-formularzy)
14. [Paginacja i zarządzanie listami](#14-paginacja-i-zarządzanie-listami)
15. [Lokalizacja](#15-lokalizacja)
16. [Podsumowanie](#16-podsumowanie)

---

## 1. Wprowadzenie

### 1.1 Cel dokumentu

Niniejsza dokumentacja opisuje architekturę, implementację oraz kluczowe mechanizmy warstwy frontendowej mobilnej aplikacji "Home Pantry" przeznaczonej na platformę Android. Aplikacja umożliwia użytkownikom zarządzanie magazynem produktów spożywczych z wykorzystaniem skanowania kodów kreskowych oraz oferuje funkcjonalności związane z przepisami kulinarnymi.

### 1.2 Zakres funkcjonalny

Aplikacja frontendowa realizuje następujące funkcjonalności:

- **Zarządzanie magazynami** - tworzenie, edycja i przeglądanie magazynów produktów
- **Zarządzanie produktami** - dodawanie, edycja i usuwanie produktów w magazynach
- **Skanowanie kodów kreskowych** - identyfikacja produktów za pomocą kamery urządzenia
- **Przepisy kulinarne** - przeglądanie, dodawanie i filtrowanie przepisów
- **Śledzenie makroskładników** - monitorowanie dziennego spożycia białka, węglowodanów i tłuszczów
- **System autoryzacji** - rejestracja, logowanie i zarządzanie sesją użytkownika
- **Personalizacja** - wybór motywu kolorystycznego (jasny/ciemny/systemowy)

### 1.3 Wymagania systemowe

| Parametr | Wartość |
|----------|---------|
| Minimalna wersja Android | 7.0 (API 24) |
| Docelowa wersja Android | 15 (API 36) |
| Wersja Java/Kotlin | 11 |
| Wymagane uprawnienia | Kamera, Dostęp do galerii |

---

## 2. Architektura aplikacji

### 2.1 Wzorzec architektoniczny MVVM

Aplikacja została zbudowana w oparciu o wzorzec architektoniczny **MVVM (Model-View-ViewModel)**, który zapewnia:

- **Separację odpowiedzialności** - logika biznesowa oddzielona od warstwy prezentacji
- **Testowalność** - możliwość testowania ViewModeli niezależnie od UI
- **Reaktywność** - automatyczne aktualizacje interfejsu przy zmianach stanu

```
┌─────────────────────────────────────────────────────────────┐
│                         VIEW                                 │
│  (Composable Functions - Jetpack Compose)                   │
│  - Renderowanie UI                                          │
│  - Obsługa interakcji użytkownika                          │
│  - Subskrypcja StateFlow                                   │
└──────────────────────┬──────────────────────────────────────┘
                       │ collectAsState()
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                      VIEWMODEL                               │
│  (AndroidViewModel)                                          │
│  - Zarządzanie stanem UI (MutableStateFlow)                │
│  - Logika prezentacji                                       │
│  - Walidacja danych                                         │
│  - Koordynacja operacji asynchronicznych                   │
└──────────────────────┬──────────────────────────────────────┘
                       │ suspend functions
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                       MODEL                                  │
│  (Services, Repositories, Data Classes)                     │
│  - Komunikacja z API (Retrofit)                            │
│  - Przechowywanie danych (DataStore)                       │
│  - Mapowanie odpowiedzi                                     │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 Przepływ danych

Przepływ danych w aplikacji jest jednokierunkowy (Unidirectional Data Flow):

1. **Użytkownik** wykonuje akcję w interfejsie (np. kliknięcie przycisku)
2. **View** wywołuje metodę w **ViewModel**
3. **ViewModel** wykonuje operację (np. wywołanie API) i aktualizuje **State**
4. **View** automatycznie reaguje na zmianę stanu i odświeża UI

```kotlin
// Przykład przepływu danych
@Composable
fun LoginScreen(viewModel: LoginViewModel) {
    val state by viewModel.loginState.collectAsState()

    // View reaguje na stan
    if (state.isLoading) {
        CircularProgressIndicator()
    }

    // Użytkownik wywołuje akcję
    Button(onClick = { viewModel.processLogin() }) {
        Text("Zaloguj")
    }
}
```

---

## 3. Struktura projektu

### 3.1 Organizacja katalogów

```
Frontend/
├── app/
│   ├── src/main/
│   │   ├── java/com/dawid/frontend/
│   │   │   │
│   │   │   ├── auth/                    # Moduł autoryzacji
│   │   │   │   ├── login/
│   │   │   │   │   ├── controller/      # LoginViewModel, LoginState
│   │   │   │   │   └── view/            # LoginScreen
│   │   │   │   ├── register/
│   │   │   │   │   ├── controller/      # RegisterViewModel, RegisterState
│   │   │   │   │   └── view/            # RegisterScreen
│   │   │   │   └── AuthService.kt       # API endpoints
│   │   │   │
│   │   │   ├── inventory/               # Moduł magazynów
│   │   │   │   ├── controller/          # InventoryViewModel, InventoryState
│   │   │   │   ├── service/             # InventoryService
│   │   │   │   └── view/                # InventoryScreen, komponenty
│   │   │   │
│   │   │   ├── inventoryItem/           # Moduł produktów
│   │   │   │   ├── controller/          # InventoryItemViewModel
│   │   │   │   ├── service/             # InventoryItemService
│   │   │   │   └── view/                # Ekrany produktów
│   │   │   │
│   │   │   ├── recipe/                  # Moduł przepisów
│   │   │   │   ├── add/                 # Dodawanie przepisów
│   │   │   │   ├── controller/          # RecipeViewModel, RecipeState
│   │   │   │   ├── service/             # RecipeService
│   │   │   │   └── view/                # RecipeScreen, komponenty
│   │   │   │
│   │   │   ├── scanner/                 # Moduł skanera
│   │   │   │   ├── controller/          # MlKitBarcodeAnalyzer
│   │   │   │   └── view/                # ScannerScreen, BarcodeScanner
│   │   │   │
│   │   │   ├── macro/                   # Moduł makroskładników
│   │   │   │   ├── daily/               # Dzienny tracker
│   │   │   │   └── history/             # Historia i wykresy
│   │   │   │
│   │   │   ├── security/                # Bezpieczeństwo
│   │   │   │   ├── CredentailManager.kt # Zarządzanie tokenami
│   │   │   │   ├── Encryptor.kt         # Szyfrowanie AES
│   │   │   │   ├── AuthInterceptor.kt   # Interceptor HTTP
│   │   │   │   └── TokenAuthenticator.kt# Odświeżanie tokenów
│   │   │   │
│   │   │   ├── global/                  # Współdzielone komponenty
│   │   │   │   ├── apiTools/            # Narzędzia API
│   │   │   │   ├── state/               # Interfejsy stanów
│   │   │   │   ├── validation/          # Walidatory
│   │   │   │   ├── views/               # Komponenty UI
│   │   │   │   └── permission/          # Obsługa uprawnień
│   │   │   │
│   │   │   ├── ui/theme/                # System motywów
│   │   │   │   ├── Color.kt             # Definicje kolorów
│   │   │   │   ├── Theme.kt             # Konfiguracja motywów
│   │   │   │   └── Type.kt              # Typografia
│   │   │   │
│   │   │   ├── dataStore/               # Persystencja ustawień
│   │   │   ├── settings/                # Ustawienia aplikacji
│   │   │   ├── profile/                 # Profil użytkownika
│   │   │   ├── index/                   # Ekran główny
│   │   │   │
│   │   │   ├── MainActivity.kt          # Punkt wejścia
│   │   │   ├── NavigationStack.kt       # Graf nawigacji
│   │   │   └── Screen.kt                # Definicje tras
│   │   │
│   │   └── res/
│   │       ├── values/strings.xml       # Teksty (EN)
│   │       ├── values-pl/strings.xml    # Teksty (PL)
│   │       └── drawable/                # Zasoby graficzne
│   │
│   └── build.gradle.kts                 # Zależności
│
└── gradle.properties                     # Konfiguracja Gradle
```

### 3.2 Konwencje nazewnictwa

| Element | Konwencja | Przykład |
|---------|-----------|----------|
| Pakiety | lowercase, funkcjonalność | `com.dawid.frontend.inventory` |
| Klasy ViewModel | PascalCase + ViewModel | `InventoryViewModel` |
| Klasy State | PascalCase + State | `InventoryState` |
| Funkcje Composable | PascalCase | `InventoryScreen()` |
| Serwisy API | PascalCase + Service | `InventoryService` |

---

## 4. Stos technologiczny

### 4.1 Główne technologie

| Technologia | Wersja | Zastosowanie |
|-------------|--------|--------------|
| **Kotlin** | 1.9+ | Język programowania |
| **Jetpack Compose** | BOM 2024+ | Framework UI |
| **Material 3** | Latest | Komponenty Material Design |
| **Retrofit 2** | 2.9+ | Klient HTTP |
| **OkHttp** | 4.x | Interceptory, cache |
| **Coroutines** | 1.7+ | Programowanie asynchroniczne |
| **ML Kit** | Latest | Rozpoznawanie kodów kreskowych |
| **CameraX** | Latest | Obsługa kamery |
| **DataStore** | 1.0+ | Persystencja preferencji |
| **Coil** | 2.x | Ładowanie obrazów |

### 4.2 Zależności (build.gradle.kts)

```kotlin
dependencies {
    // Jetpack Compose
    implementation(platform("androidx.compose:compose-bom:2024.x.x"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.navigation:navigation-compose")

    // Lifecycle & ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx")
    implementation("androidx.lifecycle:lifecycle-runtime-compose")

    // Networking
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp")
    implementation("com.squareup.okhttp3:logging-interceptor")

    // Security
    implementation("com.auth0.android:jwtdecode:2.0.0")

    // Camera & Barcode
    implementation("androidx.camera:camera-core")
    implementation("androidx.camera:camera-camera2")
    implementation("androidx.camera:camera-lifecycle")
    implementation("androidx.camera:camera-view")
    implementation("androidx.camera:camera-mlkit-vision")
    implementation("com.google.mlkit:barcode-scanning")

    // Storage
    implementation("androidx.datastore:datastore-preferences")

    // Image Loading
    implementation("io.coil-kt:coil-compose:2.x")

    // Time
    implementation("com.jakewharton.threetenabp:threetenabp:1.x")
}
```

### 4.3 Uzasadnienie wyboru technologii

#### Jetpack Compose
- **Deklaratywny UI** - prostsze zarządzanie stanem niż XML + View Binding
- **Kotlin-first** - pełna integracja z Kotlinem
- **Hot Reload** - szybsze iteracje podczas rozwoju
- **Mniejsza ilość kodu** - brak boilerplate'u charakterystycznego dla Views

#### Retrofit + OkHttp
- **Mature ecosystem** - stabilna, dobrze udokumentowana biblioteka
- **Interceptory** - łatwe dodawanie autoryzacji, logowania
- **Serializacja** - automatyczna konwersja JSON ↔ obiekty Kotlin

#### ML Kit
- **On-device processing** - rozpoznawanie offline, bez opóźnień sieciowych
- **Wsparcie Google** - regularne aktualizacje, wysoka dokładność
- **Integracja z CameraX** - natywna obsługa strumienia kamery

---

## 5. Nawigacja i ekrany

### 5.1 Graf nawigacji

Aplikacja wykorzystuje **Jetpack Compose Navigation** do zarządzania nawigacją między ekranami.

```kotlin
// Screen.kt - definicje tras
sealed class Screen(val route: String) {
    // Autoryzacja
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")

    // Główne ekrany
    object Home : Screen("home")
    object Inventory : Screen("inventory")
    object InventoryDetails : Screen("inventory_details")
    object InventoryAdd : Screen("inventory_add")

    // Produkty
    object InventoryItem : Screen("inventory_item")
    object InventoryItemAdd : Screen("inventory_item_add")
    object InventoryItemDetails : Screen("inventory_item_details")

    // Przepisy
    object Recipe : Screen("recipe")
    object RecipeAdd : Screen("recipe_add")
    object RecipeDetails : Screen("recipe_details")

    // Makro
    object DailyMacro : Screen("daily_macro")
    object MacroHistory : Screen("macro_history")

    // Skaner
    object Scanner : Screen("scanner")

    // Ustawienia i profil
    object Account : Screen("account")
    object Setting : Screen("setting")
    object PasswordChange : Screen("password_change")

    // Informacyjne
    object TermOfUse : Screen("term_of_use")
    object PrivacyPolicy : Screen("privacy_policy")
    object Support : Screen("support")
    object About : Screen("about")

    // Argumenty dynamiczne
    object Args {
        var REGISTER_SUCCESS: String = ""
    }
}
```

### 5.2 Implementacja nawigacji

```kotlin
// NavigationStack.kt
@Composable
fun NavigationStack(
    navController: NavHostController,
    settingsRepository: SettingsRepository
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // Ekrany bez argumentów
        composable(route = Screen.Login.route) {
            LoginScreen(navController = navController)
        }

        composable(route = Screen.Home.route) {
            IndexScreen(navController = navController)
        }

        // Ekrany z argumentami
        composable(
            route = Screen.InventoryDetails.route + "/{inventoryId}",
            arguments = listOf(navArgument("inventoryId") { type = NavType.IntType })
        ) { backStackEntry ->
            val inventoryId = backStackEntry.arguments?.getInt("inventoryId")
            InventoryDetailsScreen(
                inventoryId = inventoryId,
                navController = navController
            )
        }

        composable(
            route = Screen.RecipeDetails.route + "/{recipeId}",
            arguments = listOf(navArgument("recipeId") { type = NavType.IntType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getInt("recipeId")
            RecipeDetailsScreen(
                recipeId = recipeId,
                navController = navController
            )
        }
    }
}
```

### 5.3 Mapa ekranów

```
┌─────────────────────────────────────────────────────────────────┐
│                        AUTORYZACJA                               │
├─────────────────────────────────────────────────────────────────┤
│  LoginScreen ──────► RegisterScreen                             │
│       │                    │                                     │
│       ▼                    │                                     │
│  ForgotPassword ◄──────────┘                                    │
└─────────────────────┬───────────────────────────────────────────┘
                      │ (po zalogowaniu)
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                      EKRAN GŁÓWNY (Home)                         │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐            │
│  │Inventory│  │ Recipe  │  │  Macro  │  │ Scanner │            │
│  └────┬────┘  └────┬────┘  └────┬────┘  └────┬────┘            │
│       │            │            │            │                   │
│       ▼            ▼            ▼            ▼                   │
│  InventoryList RecipeList  DailyMacro  ScannerScreen            │
│       │            │            │                                │
│       ▼            ▼            ▼                                │
│  InventoryItem RecipeDetails MacroHistory                       │
│       │                                                          │
│       ▼                                                          │
│  ItemDetails                                                     │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                    PANEL BOCZNY (Drawer)                         │
├─────────────────────────────────────────────────────────────────┤
│  Account ───► PasswordChange                                    │
│  Settings                                                        │
│  Notifications                                                   │
│  Support                                                         │
│  TermOfUse                                                       │
│  PrivacyPolicy                                                   │
│  About                                                           │
└─────────────────────────────────────────────────────────────────┘
```

---

## 6. Moduły funkcjonalne

### 6.1 Moduł autoryzacji (auth/)

#### Funkcjonalności
- Logowanie użytkownika (username + password)
- Rejestracja nowego konta
- Odzyskiwanie hasła
- Automatyczne logowanie przy ważnym tokenie
- Odświeżanie tokenów JWT

#### Struktura

```
auth/
├── login/
│   ├── controller/
│   │   ├── LoginViewModel.kt      # Logika logowania
│   │   └── LoginState.kt          # Stan formularza
│   └── view/
│       └── LoginScreen.kt         # UI logowania
├── register/
│   ├── controller/
│   │   ├── RegisterViewModel.kt   # Logika rejestracji
│   │   └── RegisterState.kt       # Stan formularza
│   └── view/
│       └── RegisterScreen.kt      # UI rejestracji
└── AuthService.kt                 # Endpointy API
```

#### API Endpoints

```kotlin
interface AuthService {
    @POST("auth/login/")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register/")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/refresh-token/")
    fun refreshToken(@Body request: RefreshRequest): Call<LoginResponse>
}
```

#### Modele danych

```kotlin
data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val token: String?,
    val refreshToken: String?
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val password_confirm: String
)
```

### 6.2 Moduł magazynów (inventory/)

#### Funkcjonalności
- Lista magazynów z paginacją
- Tworzenie nowego magazynu
- Szczegóły magazynu
- Edycja magazynu

#### Stan i ViewModel

```kotlin
data class InventoryState(
    override val items: List<Inventory> = emptyList(),
    override val isLoading: Boolean = false,
    override val error: String? = null,
    override val isSuccess: Boolean = false,
    override val currentPage: Int = 1,
    override val totalPages: Int = 1,
    override val hasNextPage: Boolean = false,
    override val isLoadingMore: Boolean = false,
    override val needsRefresh: Boolean = true
) : PaginatedUiState<Inventory>

class InventoryViewModel : AndroidViewModel(application) {
    private val _inventoryState = MutableStateFlow(InventoryState())
    val inventoryState: StateFlow<InventoryState> = _inventoryState.asStateFlow()

    fun loadInventories() { /* ... */ }
    fun loadMoreInventories() { /* ... */ }
    fun clearError() { /* ... */ }
}
```

### 6.3 Moduł produktów (inventoryItem/)

#### Funkcjonalności
- Lista produktów w magazynie
- Dodawanie produktu (ręcznie lub przez skaner)
- Szczegóły produktu
- Edycja ilości
- Usuwanie produktu

#### Model danych

```kotlin
data class InventoryItem(
    val id: Int,
    val name: String,
    val quantity: Int,
    val inventory: Int,  // FK do magazynu
    val image: String?
)

data class InventoryItemDto(
    val id: Int,
    val name: String,
    val quantity: Int,
    val inventoryName: String,
    val unit: String?,
    val image: String?
)
```

### 6.4 Moduł przepisów (recipe/)

#### Funkcjonalności
- Lista przepisów z paginacją i sortowaniem
- Filtrowanie przepisów dostępnych (posiadane składniki)
- Dodawanie nowego przepisu
- Szczegóły przepisu ze składnikami
- Wyszukiwanie składników z debounce

#### Stan przepisu

```kotlin
data class RecipeState(
    override val items: List<Recipe> = emptyList(),
    override val isLoading: Boolean = false,
    override val error: String? = null,
    override val isSuccess: Boolean = false,
    override val currentPage: Int = 1,
    override val totalPages: Int = 1,
    override val hasNextPage: Boolean = false,
    override val isLoadingMore: Boolean = false,
    override val needsRefresh: Boolean = true,
    val selectedSort: String = "Alfabetycznie (A-Z)",
    val onlyAvailable: Boolean = false
) : PaginatedUiState<Recipe>
```

#### Model przepisu

```kotlin
data class Recipe(
    val id: Int,
    val name: String,
    val description: String?,
    val imageUrl: String?,
    val isAvailable: Boolean,
    val cook_time_minutes: Int?,
    val usage: Int,
    val created_at: String?,
    val last_used_at: String?,
    val ingredients: List<Ingredient>
)

data class Ingredient(
    val productId: Int,
    val name: String,
    val amount: Float,
    val unit: String
)
```

### 6.5 Moduł makroskładników (macro/)

#### Funkcjonalności
- Ustawianie dziennych celów (białko, tłuszcze, węglowodany)
- Śledzenie postępu w czasie rzeczywistym
- Historia spożycia z wykresami
- Wybór zakresu dat

#### Komponenty

```
macro/
├── daily/
│   ├── controller/
│   │   ├── DailyMacroViewModel.kt
│   │   └── DailyMacroState.kt
│   └── view/
│       ├── DailyMacroScreen.kt
│       └── DailyMacroSetGoalsSection.kt
└── history/
    ├── controller/
    │   ├── MacroHistoryViewModel.kt
    │   └── MacroHistoryState.kt
    └── view/
        ├── MacroHistoryScreen.kt
        ├── NutritionChart.kt
        └── ListChart.kt
```

---

## 7. Warstwa prezentacji (UI)

### 7.1 Komponenty bazowe

Aplikacja wykorzystuje zestaw współdzielonych komponentów UI zlokalizowanych w `global/views/`:

#### Komponenty formularzy

```kotlin
// FormTextField - pole tekstowe z ikoną
@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    error: String? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
)

// FormPasswordField - pole hasła z przełącznikiem widoczności
@Composable
fun FormPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isVisible: Boolean,
    onVisibilityChange: () -> Unit,
    error: String? = null,
    strengthPair: Pair<Float, Color>? = null
)

// FormSubmitButton - przycisk z obsługą ładowania
@Composable
fun FormSubmitButton(
    text: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    enabled: Boolean = true
)
```

#### Komponenty list

```kotlin
// PaginatedListScreen - ekran listy z paginacją
@Composable
inline fun <reified T> PaginatedListScreen(
    state: PaginatedUiState<T>,
    screenTitle: String,
    emptyTitle: String,
    emptyDescription: String,
    emptyButtonText: String,
    emptyIcon: ImageVector,
    cardCompose: @Composable (T, Modifier, () -> Unit) -> Unit,
    detailsScreen: Screen,
    onLoadMore: () -> Unit,
    onClearError: () -> Unit,
    onRetry: (() -> Unit)? = null,
    navController: NavController
)

// LazyPaginatedColumn - kolumna z automatycznym ładowaniem
@Composable
fun <T> LazyPaginatedColumn(
    state: PaginatedUiState<T>,
    onLoadMore: () -> Unit,
    itemContent: @Composable (T) -> Unit,
    loadMoreThreshold: Int = 3
)
```

#### Komponenty błędów

```kotlin
// ErrorBanner - baner z komunikatem błędu
@Composable
fun ErrorBanner(message: String)

// ApiErrorBanner - baner z możliwością ponowienia
@Composable
fun ApiErrorBanner(
    error: String?,
    onDismiss: () -> Unit,
    onRetry: (() -> Unit)? = null
)

// ErrorMessageRow - wiersz błędu pod polem
@Composable
fun ErrorMessageRow(message: String?)
```

### 7.2 Ekran bazowy

```kotlin
@Composable
fun BaseScreen(
    navController: NavController,
    title: String,
    showBackButton: Boolean = true,
    showBottomNav: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = { DrawerContent(navController) }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        if (showBackButton) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back")
                            }
                        }
                    },
                    actions = actions
                )
            },
            bottomBar = {
                if (showBottomNav) {
                    BottomNav(navController, drawerState)
                }
            }
        ) { padding ->
            content(padding)
        }
    }
}
```

### 7.3 Nawigacja dolna

```kotlin
@Composable
fun BottomNav(
    navController: NavController,
    drawerState: DrawerState
) {
    val items = listOf(
        BottomNavItem(Screen.Home, Icons.Filled.Home, "Strona główna"),
        BottomNavItem(Screen.Inventory, Icons.Filled.Inventory, "Magazyny"),
        BottomNavItem(Screen.Scanner, Icons.Filled.QrCodeScanner, "Skanuj"),
        BottomNavItem(Screen.Recipe, Icons.Filled.Restaurant, "Przepisy"),
        BottomNavItem(Screen.DailyMacro, Icons.Filled.BarChart, "Makro")
    )

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.screen.route,
                onClick = { navController.navigate(item.screen.route) },
                icon = { Icon(item.icon, item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
```

---

## 8. Zarządzanie stanem

### 8.1 Interfejsy stanów

```kotlin
// global/state/UiState.kt

/**
 * Bazowy interfejs stanu UI
 */
interface BaseUiState {
    val isLoading: Boolean
    val error: String?
    val isSuccess: Boolean
}

/**
 * Interfejs dla stanów z paginacją
 */
interface PaginatedUiState<T> : BaseUiState {
    val items: List<T>
    val currentPage: Int
    val totalPages: Int
    val hasNextPage: Boolean
    val isLoadingMore: Boolean
    val needsRefresh: Boolean
}

/**
 * Domyślna implementacja stanu listy
 */
data class ListState<T>(
    override val items: List<T> = emptyList(),
    override val isLoading: Boolean = false,
    override val error: String? = null,
    override val isSuccess: Boolean = false,
    override val currentPage: Int = 1,
    override val totalPages: Int = 1,
    override val hasNextPage: Boolean = false,
    override val isLoadingMore: Boolean = false,
    override val needsRefresh: Boolean = true
) : PaginatedUiState<T>
```

### 8.2 StateFlow w ViewModelu

```kotlin
class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    // Prywatny mutowalny stan
    private val _inventoryState = MutableStateFlow(InventoryState())

    // Publiczny niemodyfikowalny stan
    val inventoryState: StateFlow<InventoryState> = _inventoryState.asStateFlow()

    // Aktualizacja stanu
    fun loadInventories() {
        viewModelScope.launch {
            _inventoryState.value = _inventoryState.value.copy(isLoading = true)

            handleApiResponse(
                call = { apiService.getInventoriesPaginated(page = 1) },
                onSuccess = { response ->
                    _inventoryState.value = _inventoryState.value.copy(
                        items = response.results,
                        isLoading = false,
                        totalPages = calculateTotalPages(response.count),
                        needsRefresh = false
                    )
                },
                onError = { message ->
                    _inventoryState.value = _inventoryState.value.copy(
                        error = message,
                        isLoading = false
                    )
                }
            )
        }
    }
}
```

### 8.3 Konsumpcja stanu w Composable

```kotlin
@Composable
fun InventoryScreen(viewModel: InventoryViewModel) {
    val state by viewModel.inventoryState.collectAsState()

    LaunchedEffect(Unit) {
        if (state.needsRefresh) {
            viewModel.loadInventories()
        }
    }

    when {
        state.isLoading -> LoadingIndicator()
        state.error != null -> ErrorScreen(state.error!!)
        state.items.isEmpty() -> EmptyState()
        else -> InventoryList(
            items = state.items,
            onLoadMore = { viewModel.loadMoreInventories() },
            isLoadingMore = state.isLoadingMore
        )
    }
}
```

---

## 9. Komunikacja z API

### 9.1 Konfiguracja Retrofit

```kotlin
// global/apiTools/RetrofitModule.kt

object RetrofitModule {
    private const val BASE_URL = "http://10.0.2.2:8000/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(context))
            .authenticator(TokenAuthenticator(context))
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}

// ApiProvider - Service Locator
object ApiProvider {
    inline fun <reified T> create(): T {
        return RetrofitModule.retrofit.create(T::class.java)
    }
}
```

### 9.2 Obsługa odpowiedzi API

```kotlin
// global/apiTools/handleApiResponse.kt

sealed class Resource<T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error<T>(val message: String) : Resource<T>()
    data class NetworkError<T>(val message: String) : Resource<T>()
    class UnknownError<T> : Resource<T>()
}

suspend fun <T> handleApiResponse(
    call: suspend () -> Response<T>,
    onSuccess: suspend (T) -> Unit,
    onError: (String) -> Unit,
    getString: (Int) -> String
) {
    try {
        val response = call()

        when {
            response.isSuccessful -> {
                response.body()?.let { onSuccess(it) }
                    ?: onError(getString(R.string.unknown_error))
            }
            response.code() == 401 -> {
                onError(getString(R.string.unauthorized))
            }
            response.code() == 404 -> {
                onError(getString(R.string.not_found))
            }
            response.code() in 500..599 -> {
                onError(getString(R.string.server_error))
            }
            else -> {
                val errorBody = response.errorBody()?.string()
                onError(parseErrorMessage(errorBody) ?: getString(R.string.unknown_error))
            }
        }
    } catch (e: UnknownHostException) {
        onError(getString(R.string.network_error))
    } catch (e: SocketTimeoutException) {
        onError(getString(R.string.timeout_error))
    } catch (e: Exception) {
        onError(getString(R.string.unknown_error))
    }
}
```

### 9.3 Model odpowiedzi paginowanej

```kotlin
// global/apiTools/PaginatedResponse.kt

data class PaginatedResponse<T>(
    val results: List<T>,
    val count: Int,
    val next: String?,
    val previous: String?
) {
    val totalPages: Int
        get() = (count + PAGE_SIZE - 1) / PAGE_SIZE

    val hasNext: Boolean
        get() = next != null

    companion object {
        const val PAGE_SIZE = 20
    }
}
```

### 9.4 Przykładowy serwis API

```kotlin
// recipe/service/RecipeService.kt

interface RecipeService {

    @GET("recipes/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("sort") sort: String? = null,
        @Query("only_available") onlyAvailable: Boolean? = null
    ): Response<PaginatedResponse<Recipe>>

    @GET("recipes/{id}/")
    suspend fun getById(@Path("id") id: Int): Response<Recipe>

    @POST("recipes/")
    suspend fun create(@Body recipe: RecipeCreateRequest): Response<Recipe>

    @PUT("recipes/{id}/")
    suspend fun update(
        @Path("id") id: Int,
        @Body recipe: RecipeUpdateRequest
    ): Response<Recipe>

    @Multipart
    @POST("recipes/")
    suspend fun createWithImage(
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<Recipe>
}
```

---

## 10. Bezpieczeństwo i autoryzacja

### 10.1 Architektura bezpieczeństwa

```
┌─────────────────────────────────────────────────────────────┐
│                      APLIKACJA                               │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌─────────────────┐        ┌─────────────────┐            │
│  │CredentialManager│◄──────►│   Encryptor     │            │
│  │                 │        │  (AES-256-GCM)  │            │
│  └────────┬────────┘        └────────┬────────┘            │
│           │                          │                      │
│           ▼                          ▼                      │
│  ┌─────────────────┐        ┌─────────────────┐            │
│  │   DataStore     │        │ Android Keystore│            │
│  │  (Encrypted)    │        │    (Hardware)   │            │
│  └─────────────────┘        └─────────────────┘            │
│                                                              │
│  ┌─────────────────────────────────────────────┐           │
│  │              OkHttp Client                   │           │
│  │  ┌─────────────────┐  ┌──────────────────┐  │           │
│  │  │ AuthInterceptor │  │TokenAuthenticator│  │           │
│  │  │ (Add Token)     │  │(Refresh Token)   │  │           │
│  │  └─────────────────┘  └──────────────────┘  │           │
│  └─────────────────────────────────────────────┘           │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

### 10.2 Szyfrowanie (Encryptor)

```kotlin
// security/Encryptor.kt

class Encryptor(private val context: Context) {

    companion object {
        private const val ALGORITHM = "AES/GCM/NoPadding"
        private const val KEY_SIZE = 256
        private const val IV_SIZE = 12
        private const val TAG_SIZE = 128
        private const val KEYSTORE_ALIAS = "home_pantry_key"
    }

    private val keyStore: KeyStore = KeyStore.getInstance("AndroidKeyStore").apply {
        load(null)
    }

    /**
     * Generuje lub pobiera klucz AES z Android Keystore
     */
    private fun getOrCreateKey(): SecretKey {
        return if (keyStore.containsAlias(KEYSTORE_ALIAS)) {
            (keyStore.getEntry(KEYSTORE_ALIAS, null) as KeyStore.SecretKeyEntry).secretKey
        } else {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            )
            keyGenerator.init(
                KeyGenParameterSpec.Builder(
                    KEYSTORE_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_SIZE)
                .build()
            )
            keyGenerator.generateKey()
        }
    }

    /**
     * Szyfruje dane używając AES-256-GCM
     */
    fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())

        val iv = cipher.iv
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

        // Łączy IV + zaszyfrowane dane
        val combined = ByteArray(iv.size + encrypted.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)

        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    /**
     * Deszyfruje dane
     */
    fun decrypt(encryptedText: String): String {
        val combined = Base64.decode(encryptedText, Base64.NO_WRAP)

        val iv = combined.copyOfRange(0, IV_SIZE)
        val encrypted = combined.copyOfRange(IV_SIZE, combined.size)

        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(TAG_SIZE, iv))

        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }
}
```

### 10.3 Zarządzanie tokenami (CredentialManager)

```kotlin
// security/CredentailManager.kt

class CredentialManager(private val context: Context) {

    private val encryptor = Encryptor(context)
    private val dataStore = context.dataStore

    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
    }

    /**
     * Zapisuje zaszyfrowany access token
     */
    suspend fun saveAccessToken(token: String) {
        val encrypted = encryptor.encrypt(token)
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = encrypted
        }
    }

    /**
     * Pobiera i deszyfruje access token
     */
    suspend fun getAccessToken(): String? {
        return dataStore.data.first()[ACCESS_TOKEN_KEY]?.let {
            try {
                encryptor.decrypt(it)
            } catch (e: Exception) {
                null
            }
        }
    }

    /**
     * Zapisuje zaszyfrowany refresh token
     */
    suspend fun saveRefreshToken(token: String) {
        val encrypted = encryptor.encrypt(token)
        dataStore.edit { preferences ->
            preferences[REFRESH_TOKEN_KEY] = encrypted
        }
    }

    /**
     * Pobiera i deszyfruje refresh token
     */
    suspend fun getRefreshToken(): String? {
        return dataStore.data.first()[REFRESH_TOKEN_KEY]?.let {
            try {
                encryptor.decrypt(it)
            } catch (e: Exception) {
                null
            }
        }
    }

    /**
     * Czyści wszystkie tokeny (wylogowanie)
     */
    suspend fun clearTokens() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }
}
```

### 10.4 Interceptor autoryzacji

```kotlin
// security/AuthInterceptor.kt

class AuthInterceptor(private val context: Context) : Interceptor {

    private val credentialManager = CredentialManager(context)

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Pobiera token synchronicznie
        val token = runBlocking {
            credentialManager.getAccessToken()
        }

        // Dodaje nagłówek autoryzacji
        val newRequest = if (token != null) {
            originalRequest.newBuilder()
                .addHeader("token", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(newRequest)
    }
}
```

### 10.5 Authenticator (odświeżanie tokenów)

```kotlin
// security/TokenAuthenticator.kt

class TokenAuthenticator(private val context: Context) : Authenticator {

    private val credentialManager = CredentialManager(context)
    private var retryCount = 0
    private val maxRetries = 3

    override fun authenticate(route: Route?, response: Response): Request? {
        // Sprawdza limit prób
        if (retryCount >= maxRetries) {
            handleLogout()
            return null
        }

        retryCount++

        // Pobiera refresh token
        val refreshToken = runBlocking {
            credentialManager.getRefreshToken()
        } ?: run {
            handleLogout()
            return null
        }

        // Próbuje odświeżyć token
        val authService = ApiProvider.create<AuthService>()
        val refreshResponse = authService
            .refreshToken(RefreshRequest(refreshToken))
            .execute()

        return if (refreshResponse.isSuccessful) {
            val newTokens = refreshResponse.body()

            // Zapisuje nowe tokeny
            runBlocking {
                newTokens?.token?.let { credentialManager.saveAccessToken(it) }
                newTokens?.refreshToken?.let { credentialManager.saveRefreshToken(it) }
            }

            retryCount = 0

            // Ponawia oryginalne żądanie z nowym tokenem
            response.request.newBuilder()
                .header("token", "Bearer ${newTokens?.token}")
                .build()
        } else {
            handleLogout()
            null
        }
    }

    private fun handleLogout() {
        runBlocking {
            credentialManager.clearTokens()
        }

        // Przekierowuje do ekranu logowania
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        context.startActivity(intent)
    }
}
```

### 10.6 Walidacja tokena JWT

```kotlin
// security/tools.kt

/**
 * Sprawdza czy access token jest ważny
 */
fun isAccessTokenValid(token: String): Boolean {
    return try {
        val jwt = JWT(token)
        val expiresAt = jwt.expiresAt

        expiresAt != null && expiresAt.after(Date())
    } catch (e: DecodeException) {
        false
    }
}
```

---

## 11. Skaner kodów kreskowych

### 11.1 Architektura skanera

```
┌─────────────────────────────────────────────────────────────┐
│                    ScannerScreen                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │                 BarcodeScanner                       │   │
│  │  ┌─────────────┐    ┌───────────────────────────┐   │   │
│  │  │   CameraX   │───►│  MlKitBarcodeAnalyzer    │   │   │
│  │  │   Preview   │    │  (ImageAnalysis.Analyzer) │   │   │
│  │  └─────────────┘    └───────────────────────────┘   │   │
│  │                              │                       │   │
│  │                              ▼                       │   │
│  │                     ┌─────────────────┐             │   │
│  │                     │   ML Kit        │             │   │
│  │                     │ BarcodeScanning │             │   │
│  │                     └─────────────────┘             │   │
│  └─────────────────────────────────────────────────────┘   │
│                              │                              │
│                              ▼                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │            DetectedBarcode                           │   │
│  │  - value: String (kod kreskowy)                     │   │
│  │  - box: Rect (pozycja na ekranie)                   │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### 11.2 Analizator ML Kit

```kotlin
// scanner/controller/MlKitBarcodeAnalyzer.kt

class MlKitBarcodeAnalyzer(
    private val onBarcodeDetected: (DetectedBarcode) -> Unit
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_QR_CODE
            )
            .build()
    )

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image ?: run {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        scanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                barcodes.firstOrNull()?.let { barcode ->
                    barcode.rawValue?.let { value ->
                        onBarcodeDetected(
                            DetectedBarcode(
                                value = value,
                                box = barcode.boundingBox
                            )
                        )
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }
}

data class DetectedBarcode(
    val value: String,
    val box: Rect?
)
```

### 11.3 Komponent kamery

```kotlin
// scanner/view/BarcodeScanner.kt

@Composable
fun BarcodeScanner(
    onBarcodeDetected: (DetectedBarcode) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraProviderFuture = remember {
        ProcessCameraProvider.getInstance(context)
    }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        },
        modifier = modifier,
        update = { previewView ->
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(
                        ContextCompat.getMainExecutor(ctx),
                        MlKitBarcodeAnalyzer(onBarcodeDetected)
                    )
                }

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                Log.e("BarcodeScanner", "Camera binding failed", e)
            }
        }
    )
}
```

### 11.4 Ekran skanera

```kotlin
// scanner/view/ScannerScreen.kt

@Composable
fun ScannerScreen(
    navController: NavController,
    onProductFound: (String) -> Unit
) {
    var detectedBarcode by remember { mutableStateOf<DetectedBarcode?>(null) }
    var showManualEntry by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    // Opóźnienie potwierdzenia (1.5s)
    LaunchedEffect(detectedBarcode) {
        detectedBarcode?.let { barcode ->
            delay(1500)
            if (!isProcessing) {
                isProcessing = true
                onProductFound(barcode.value)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Podgląd kamery
        BarcodeScanner(
            onBarcodeDetected = { barcode ->
                if (!isProcessing) {
                    detectedBarcode = barcode
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Ramka skanera
        ScannerOverlay(
            detectedBox = detectedBarcode?.box,
            modifier = Modifier.fillMaxSize()
        )

        // Przycisk ręcznego wprowadzania
        FloatingActionButton(
            onClick = { showManualEntry = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Edit, "Wprowadź ręcznie")
        }

        // Wykryty produkt
        detectedBarcode?.let { barcode ->
            DetectedProductCard(
                barcode = barcode.value,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }

    // Dialog ręcznego wprowadzania
    if (showManualEntry) {
        ManualBarcodeDialog(
            onDismiss = { showManualEntry = false },
            onConfirm = { code ->
                showManualEntry = false
                onProductFound(code)
            }
        )
    }
}
```

### 11.5 Obsługa uprawnień

```kotlin
// global/permission/PermissionRequester.kt

@Composable
fun PermissionRequester(
    permission: String,
    onGranted: @Composable () -> Unit,
    onDenied: @Composable () -> Unit
) {
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                LocalContext.current,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            launcher.launch(permission)
        }
    }

    if (hasPermission) {
        onGranted()
    } else {
        onDenied()
    }
}

// Użycie w ScannerScreen
@Composable
fun ScannerScreenWithPermission(navController: NavController) {
    PermissionRequester(
        permission = Manifest.permission.CAMERA,
        onGranted = {
            ScannerScreen(navController = navController)
        },
        onDenied = {
            CameraPermissionDeniedScreen(
                onRequestAgain = { /* ... */ }
            )
        }
    )
}
```

---

## 12. System motywów

### 12.1 Definicja kolorów

```kotlin
// ui/theme/Color.kt

// Kolory jasnego motywu
val LightBackground = Color(0xFFFFFFFF)
val LightCard = Color(0xFFF5F5F7)
val LightTextPrimary = Color(0xFF003366)
val LightText = Color(0xFF333333)
val LightTextSecondary = Color(0xFF6B7280)
val LightAccent = Color(0xFF007BFF)
val LightBorder = Color(0xFFD1D5DB)

// Kolory ciemnego motywu
val DarkBackground = Color(0xFF000000)
val DarkCard = Color(0xFF1C1C1E)
val DarkTextPrimary = Color(0xFF53D22D)
val DarkText = Color(0xFFFFFFFF)
val DarkTextSecondary = Color(0xFF9CA3AF)
val DarkAccent = Color(0xFF4299E1)
val DarkBorder = Color(0xFF4B5563)

// Kolory współdzielone
val ErrorRed = Color(0xFFD32F2F)
val SuccessGreen = Color(0xFF4CAF50)
val WarningOrange = Color(0xFFFF9800)

// Siła hasła
val PasswordStrengthWeak = Color(0xFFF87171)
val PasswordStrengthMedium = Color(0xFFFBBF24)
val PasswordStrengthStrong = Color(0xFF34D399)
```

### 12.2 Schemat kolorów

```kotlin
// ui/theme/Theme.kt

data class CustomColorSchema(
    val background: Color,
    val card: Color,
    val textPrimary: Color,
    val defaultText: Color,
    val textSecondary: Color,
    val accent: Color,
    val borderColor: Color,
    val error: Color = ErrorRed,
    val success: Color = SuccessGreen,
    val warning: Color = WarningOrange
)

val LightColorScheme = CustomColorSchema(
    background = LightBackground,
    card = LightCard,
    textPrimary = LightTextPrimary,
    defaultText = LightText,
    textSecondary = LightTextSecondary,
    accent = LightAccent,
    borderColor = LightBorder
)

val DarkColorScheme = CustomColorSchema(
    background = DarkBackground,
    card = DarkCard,
    textPrimary = DarkTextPrimary,
    defaultText = DarkText,
    textSecondary = DarkTextSecondary,
    accent = DarkAccent,
    borderColor = DarkBorder
)
```

### 12.3 Provider motywu

```kotlin
// ui/theme/Theme.kt

val LocalFrontendColors = staticCompositionLocalOf { LightColorScheme }

object CustomFrontendTheme {
    val colors: CustomColorSchema
        @Composable
        @ReadOnlyComposable
        get() = LocalFrontendColors.current
}

@Composable
fun FrontendTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit
) {
    val isDarkTheme = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDarkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalFrontendColors provides colorScheme) {
        MaterialTheme(
            colorScheme = if (isDarkTheme) {
                darkColorScheme(
                    primary = colorScheme.accent,
                    background = colorScheme.background,
                    surface = colorScheme.card
                )
            } else {
                lightColorScheme(
                    primary = colorScheme.accent,
                    background = colorScheme.background,
                    surface = colorScheme.card
                )
            },
            content = content
        )
    }
}
```

### 12.4 Persystencja motywu

```kotlin
// dataStore/SettingsRepository.kt

class SettingsRepository(private val context: Context) {

    private val dataStore = context.settingsDataStore

    companion object {
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
    }

    val themeMode: Flow<String> = dataStore.data.map { preferences ->
        preferences[THEME_MODE_KEY] ?: "system"
    }

    suspend fun setThemeMode(mode: String) {
        dataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = mode
        }
    }
}
```

### 12.5 Użycie w komponentach

```kotlin
@Composable
fun ThemedCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = CustomFrontendTheme.colors.card
        ),
        border = BorderStroke(1.dp, CustomFrontendTheme.colors.borderColor)
    ) {
        content()
    }
}

@Composable
fun ThemedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current
) {
    Text(
        text = text,
        color = CustomFrontendTheme.colors.defaultText,
        style = style,
        modifier = modifier
    )
}
```

---

## 13. Walidacja formularzy

### 13.1 FormValidator

```kotlin
// global/validation/FormValidator.kt

object FormValidator {

    private const val MIN_LOGIN_LENGTH = 4
    private const val MIN_PASSWORD_LENGTH = 1
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    /**
     * Waliduje login
     * @return komunikat błędu lub null jeśli poprawny
     */
    fun validateLogin(
        login: String,
        emptyError: String,
        tooShortError: String
    ): String? {
        return when {
            login.isBlank() -> emptyError
            login.length < MIN_LOGIN_LENGTH -> tooShortError
            else -> null
        }
    }

    /**
     * Waliduje email
     */
    fun validateEmail(
        email: String,
        emptyError: String,
        invalidError: String
    ): String? {
        return when {
            email.isBlank() -> emptyError
            !EMAIL_REGEX.matches(email) -> invalidError
            else -> null
        }
    }

    /**
     * Waliduje hasło
     */
    fun validatePassword(
        password: String,
        emptyError: String
    ): String? {
        return when {
            password.isBlank() -> emptyError
            else -> null
        }
    }

    /**
     * Waliduje zgodność haseł
     */
    fun validatePasswordMatch(
        password: String,
        confirmPassword: String,
        mismatchError: String
    ): String? {
        return if (password != confirmPassword) mismatchError else null
    }

    /**
     * Oblicza siłę hasła (0-3)
     */
    fun calculatePasswordStrength(password: String): Int {
        var strength = 0

        if (password.length >= 8) strength++
        if (password.any { it.isDigit() }) strength++
        if (password.any { it.isUpperCase() }) strength++
        if (password.any { !it.isLetterOrDigit() }) strength++

        return minOf(strength, 3)
    }
}
```

### 13.2 Użycie w ViewModel

```kotlin
// auth/login/controller/LoginViewModel.kt

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    lateinit var getString: (Int) -> String
    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    private fun validateForm(): Boolean {
        val login = _loginState.value.login
        val password = _loginState.value.password

        val loginError = FormValidator.validateLogin(
            login = login,
            emptyError = getString(R.string.login_empty),
            tooShortError = getString(R.string.login_to_short)
        )

        val passwordError = FormValidator.validatePassword(
            password = password,
            emptyError = getString(R.string.password_empty)
        )

        _loginState.value = _loginState.value.copy(
            loginError = loginError,
            passwordError = passwordError,
            error = if (loginError != null || passwordError != null) {
                getString(R.string.form_error)
            } else null
        )

        return loginError == null && passwordError == null
    }

    fun processLogin() {
        // Wyczyść poprzednie błędy
        _loginState.value = _loginState.value.copy(
            error = null,
            loginError = null,
            passwordError = null
        )

        // Waliduj formularz
        if (!validateForm()) {
            return
        }

        // Wykonaj logowanie
        viewModelScope.launch {
            // ...
        }
    }
}
```

---

## 14. Paginacja i zarządzanie listami

### 14.1 Interfejs stanu paginacji

```kotlin
// global/state/UiState.kt

interface PaginatedUiState<T> : BaseUiState {
    val items: List<T>
    val currentPage: Int
    val totalPages: Int
    val hasNextPage: Boolean
    val isLoadingMore: Boolean
    val needsRefresh: Boolean
}

data class PaginationInfo(
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val pageSize: Int = 20,
    val totalItems: Int = 0
) {
    val hasNextPage: Boolean
        get() = currentPage < totalPages
}
```

### 14.2 Komponent listy z paginacją

```kotlin
// global/views/list/LazyPaginatedColumn.kt

@Composable
fun <T> LazyPaginatedColumn(
    state: PaginatedUiState<T>,
    onLoadMore: () -> Unit,
    itemKey: (T) -> Any,
    modifier: Modifier = Modifier,
    loadMoreThreshold: Int = 3,
    itemContent: @Composable (T) -> Unit
) {
    val listState = rememberLazyListState()

    // Wykrywa zbliżanie się do końca listy
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = state.items.size

            lastVisibleIndex >= totalItems - loadMoreThreshold &&
            state.hasNextPage &&
            !state.isLoadingMore &&
            !state.isLoading
        }
    }

    // Automatyczne ładowanie kolejnych elementów
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            onLoadMore()
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
    ) {
        items(
            items = state.items,
            key = itemKey
        ) { item ->
            itemContent(item)
        }

        // Wskaźnik ładowania na końcu
        if (state.isLoadingMore) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
```

### 14.3 Ekran listy z paginacją

```kotlin
// global/views/list/PaginatedListScreen.kt

@Composable
inline fun <reified T> PaginatedListScreen(
    state: PaginatedUiState<T>,
    screenTitle: String,
    emptyTitle: String,
    emptyDescription: String,
    emptyButtonText: String,
    emptyIcon: ImageVector,
    crossinline cardCompose: @Composable (T, Modifier, () -> Unit) -> Unit,
    detailsScreen: Screen,
    noinline onLoadMore: () -> Unit,
    noinline onClearError: () -> Unit,
    noinline onRetry: (() -> Unit)? = null,
    navController: NavController,
    noinline onEmptyButtonClick: () -> Unit = {},
    noinline onAddClick: (() -> Unit)? = null,
    noinline onSortClick: (() -> Unit)? = null,
    noinline itemKey: (T) -> Any = { it.hashCode() }
) {
    BaseScreen(
        navController = navController,
        title = screenTitle,
        actions = {
            onSortClick?.let {
                IconButton(onClick = it) {
                    Icon(Icons.Default.Sort, "Sortuj")
                }
            }
            onAddClick?.let {
                IconButton(onClick = it) {
                    Icon(Icons.Default.Add, "Dodaj")
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                state.isLoading && state.items.isEmpty() -> {
                    LoadingIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.items.isEmpty() -> {
                    EmptyState(
                        title = emptyTitle,
                        description = emptyDescription,
                        buttonText = emptyButtonText,
                        icon = emptyIcon,
                        onButtonClick = onEmptyButtonClick,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyPaginatedColumn(
                        state = state,
                        onLoadMore = onLoadMore,
                        itemKey = itemKey,
                        modifier = Modifier.fillMaxSize()
                    ) { item ->
                        cardCompose(item, Modifier.fillMaxWidth()) {
                            // Nawigacja do szczegółów
                            val id = (item as? Any)?.let {
                                it::class.java.getDeclaredField("id").apply {
                                    isAccessible = true
                                }.get(it) as? Int
                            }
                            id?.let {
                                navController.navigate("${detailsScreen.route}/$it")
                            }
                        }
                    }
                }
            }

            // Baner błędu
            ApiErrorBanner(
                error = state.error,
                onDismiss = onClearError,
                onRetry = onRetry,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}
```

### 14.4 Implementacja w ViewModel

```kotlin
// inventory/controller/InventoryViewModel.kt

class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val PAGE_SIZE = 20
    }

    private val _inventoryState = MutableStateFlow(InventoryState())
    val inventoryState: StateFlow<InventoryState> = _inventoryState.asStateFlow()

    private val apiService = ApiProvider.create<InventoryService>()

    fun loadInventories() {
        viewModelScope.launch {
            _inventoryState.value = _inventoryState.value.copy(
                isLoading = true,
                error = null
            )

            handleApiResponse(
                call = {
                    apiService.getInventoriesPaginated(
                        page = 1,
                        pageSize = PAGE_SIZE
                    )
                },
                onSuccess = { response ->
                    _inventoryState.value = _inventoryState.value.copy(
                        items = response.results,
                        currentPage = 1,
                        totalPages = response.totalPages,
                        hasNextPage = response.hasNext,
                        isLoading = false,
                        needsRefresh = false
                    )
                },
                getString = getString,
                onError = { message ->
                    _inventoryState.value = _inventoryState.value.copy(
                        error = message,
                        isLoading = false
                    )
                }
            )
        }
    }

    fun loadMoreInventories() {
        val currentState = _inventoryState.value

        // Zapobiega wielokrotnemu ładowaniu
        if (currentState.isLoadingMore || !currentState.hasNextPage) {
            return
        }

        viewModelScope.launch {
            _inventoryState.value = currentState.copy(isLoadingMore = true)

            val nextPage = currentState.currentPage + 1

            handleApiResponse(
                call = {
                    apiService.getInventoriesPaginated(
                        page = nextPage,
                        pageSize = PAGE_SIZE
                    )
                },
                onSuccess = { response ->
                    _inventoryState.value = _inventoryState.value.copy(
                        items = currentState.items + response.results,
                        currentPage = nextPage,
                        hasNextPage = response.hasNext,
                        isLoadingMore = false
                    )
                },
                getString = getString,
                onError = { message ->
                    _inventoryState.value = _inventoryState.value.copy(
                        error = message,
                        isLoadingMore = false
                    )
                }
            )
        }
    }

    fun clearError() {
        _inventoryState.value = _inventoryState.value.copy(error = null)
    }
}
```

---

## 15. Lokalizacja

### 15.1 Obsługiwane języki

| Język | Katalog | Status |
|-------|---------|--------|
| Angielski | `values/strings.xml` | Domyślny |
| Polski | `values-pl/strings.xml` | Pełne tłumaczenie |

### 15.2 Przykładowe zasoby tekstowe

```xml
<!-- values/strings.xml (English) -->
<resources>
    <!-- Auth -->
    <string name="welcome_back">Welcome Back</string>
    <string name="login_to_continue">Login to continue</string>
    <string name="login">Login</string>
    <string name="password">Password</string>
    <string name="login_submit">Sign In</string>
    <string name="forgot_password">Forgot Password?</string>
    <string name="no_account">Don\'t have an account?</string>
    <string name="create_account">Create Account</string>

    <!-- Validation -->
    <string name="login_empty">Login is required</string>
    <string name="login_to_short">Login must be at least 4 characters</string>
    <string name="password_empty">Password is required</string>
    <string name="email_empty">Email is required</string>
    <string name="email_invalid">Invalid email format</string>
    <string name="password_does_not_match">Passwords do not match</string>

    <!-- Inventory -->
    <string name="inventory">Inventory</string>
    <string name="empty_inventory_title">No Inventories Yet</string>
    <string name="empty_inventory_description">Create your first inventory to start managing products</string>

    <!-- Recipe -->
    <string name="recipe">Recipes</string>
    <string name="empty_recipe_title">No Recipes</string>
    <string name="empty_recipe_description">Add your first recipe</string>

    <!-- Errors -->
    <string name="network_error">No internet connection</string>
    <string name="server_error">Server error. Please try again later</string>
    <string name="unknown_error">Something went wrong</string>

    <!-- Pagination -->
    <string name="loading_more">Loading more…</string>
    <string name="retry">Retry</string>
</resources>
```

```xml
<!-- values-pl/strings.xml (Polski) -->
<resources>
    <!-- Auth -->
    <string name="welcome_back">Witaj ponownie</string>
    <string name="login_to_continue">Zaloguj się, aby kontynuować</string>
    <string name="login">Login</string>
    <string name="password">Hasło</string>
    <string name="login_submit">Zaloguj się</string>
    <string name="forgot_password">Zapomniałeś hasła?</string>
    <string name="no_account">Nie masz konta?</string>
    <string name="create_account">Utwórz konto</string>

    <!-- Validation -->
    <string name="login_empty">Login jest wymagany</string>
    <string name="login_to_short">Login musi mieć minimum 4 znaki</string>
    <string name="password_empty">Hasło jest wymagane</string>
    <string name="email_empty">Email jest wymagany</string>
    <string name="email_invalid">Niepoprawny format email</string>
    <string name="password_does_not_match">Hasła nie są identyczne</string>

    <!-- Inventory -->
    <string name="inventory">Magazyny</string>
    <string name="empty_inventory_title">Brak magazynów</string>
    <string name="empty_inventory_description">Stwórz pierwszy magazyn, aby zarządzać produktami</string>

    <!-- Recipe -->
    <string name="recipe">Przepisy</string>
    <string name="empty_recipe_title">Brak przepisów</string>
    <string name="empty_recipe_description">Dodaj swój pierwszy przepis</string>

    <!-- Errors -->
    <string name="network_error">Brak połączenia z internetem</string>
    <string name="server_error">Błąd serwera. Spróbuj ponownie później</string>
    <string name="unknown_error">Coś poszło nie tak</string>

    <!-- Pagination -->
    <string name="loading_more">Ładowanie…</string>
    <string name="retry">Ponów</string>
</resources>
```

### 15.3 Użycie w kodzie

```kotlin
// W Composable
@Composable
fun LoginScreen() {
    Text(text = stringResource(R.string.welcome_back))

    OutlinedTextField(
        label = { Text(stringResource(R.string.login)) },
        placeholder = { Text(stringResource(R.string.put_login)) }
    )
}

// W ViewModel (przez callback)
class LoginViewModel : AndroidViewModel(application) {
    lateinit var getString: (Int) -> String

    private fun validateForm(): Boolean {
        val loginError = FormValidator.validateLogin(
            login = state.login,
            emptyError = getString(R.string.login_empty),
            tooShortError = getString(R.string.login_to_short)
        )
        // ...
    }
}

// Przekazanie callbacku w Screen
@Composable
fun LoginScreen(viewModel: LoginViewModel) {
    val context = LocalContext.current
    viewModel.getString = { resId -> context.getString(resId) }
    // ...
}
```

---

## 16. Podsumowanie

### 16.1 Kluczowe cechy architektury

| Aspekt | Rozwiązanie |
|--------|-------------|
| **Architektura** | MVVM z jednokierunkowym przepływem danych |
| **UI Framework** | Jetpack Compose z Material 3 |
| **Stan** | StateFlow + MutableStateFlow |
| **Nawigacja** | Compose Navigation z typowanymi trasami |
| **API** | Retrofit 2 + OkHttp z interceptorami |
| **Bezpieczeństwo** | AES-256-GCM + Android Keystore |
| **Skaner** | CameraX + ML Kit Barcode Scanning |
| **Motywy** | Dynamiczny system jasny/ciemny/systemowy |
| **Lokalizacja** | Android Resources (EN/PL) |

### 16.2 Zalety przyjętych rozwiązań

1. **Separacja warstw** - łatwość testowania i utrzymania kodu
2. **Reaktywność** - automatyczne aktualizacje UI przy zmianach stanu
3. **Bezpieczeństwo** - szyfrowanie tokenów, automatyczne odświeżanie
4. **Skalowalność** - paginacja, lazy loading, cache obrazów
5. **UX** - offline barcode scanning, wsparcie dla gestów
6. **Lokalizacja** - pełne wsparcie dla wielu języków

### 16.3 Metryki projektu

| Metryka | Wartość |
|---------|---------|
| Liczba plików Kotlin | ~160 |
| Liczba ekranów | 26 |
| Liczba ViewModeli | ~16 |
| Liczba serwisów API | 4 |
| Zasoby tekstowe | 172 stringów |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 36 (Android 15) |

### 16.4 Diagram zależności modułów

```
┌─────────────────────────────────────────────────────────────────┐
│                        MainActivity                              │
│                             │                                    │
│                     NavigationStack                              │
│                             │                                    │
├─────────────────────────────┼────────────────────────────────────┤
│                             ▼                                    │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐            │
│  │  auth   │  │inventory│  │ recipe  │  │ scanner │            │
│  └────┬────┘  └────┬────┘  └────┬────┘  └────┬────┘            │
│       │            │            │            │                   │
│       └────────────┴─────┬──────┴────────────┘                  │
│                          ▼                                       │
│                    ┌──────────┐                                  │
│                    │  global  │                                  │
│                    ├──────────┤                                  │
│                    │ apiTools │                                  │
│                    │ state    │                                  │
│                    │ views    │                                  │
│                    │validation│                                  │
│                    │permission│                                  │
│                    └────┬─────┘                                  │
│                         │                                        │
│            ┌────────────┴────────────┐                          │
│            ▼                         ▼                          │
│       ┌─────────┐              ┌──────────┐                     │
│       │security │              │ ui/theme │                     │
│       └─────────┘              └──────────┘                     │
└─────────────────────────────────────────────────────────────────┘
```

---

## Załączniki

### A. Główne biblioteki zewnętrzne

| Biblioteka | Wersja | Licencja | Zastosowanie |
|------------|--------|----------|--------------|
| Jetpack Compose | BOM 2024 | Apache 2.0 | Framework UI |
| Retrofit | 2.9.0 | Apache 2.0 | HTTP Client |
| ML Kit Barcode | Latest | Apache 2.0 | Skanowanie kodów |
| CameraX | Latest | Apache 2.0 | Obsługa kamery |
| Coil | 2.x | Apache 2.0 | Ładowanie obrazów |
| JWT Decode | 2.0.0 | MIT | Dekodowanie tokenów |
| ThreeTenABP | 1.x | Apache 2.0 | API dat (backport) |

### B. Wymagane uprawnienia (AndroidManifest.xml)

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />

<uses-feature android:name="android.hardware.camera" android:required="false" />
```

### C. ProGuard Rules

```proguard
# Retrofit
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }

# Gson
-keep class com.dawid.frontend.**.model.** { *; }
-keep class com.dawid.frontend.auth.** { *; }
-keep class com.dawid.frontend.inventory.** { *; }
-keep class com.dawid.frontend.recipe.** { *; }

# ML Kit
-keep class com.google.mlkit.** { *; }
```

---

*Dokumentacja wygenerowana: Styczeń 2026*
*Wersja aplikacji: 1.0.0*
