package com.example.midterm_umer_haider

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// Data Models
data class NobelPrizesResponse(@SerializedName("nobelPrizes") val nobelPrizes: List<NobelPrize>)
data class NobelPrize(
    @SerializedName("awardYear") val awardYear: String,
    @SerializedName("category") val category: Category,
    @SerializedName("categoryFullName") val categoryFullName: CategoryFullName,
    @SerializedName("dateAwarded") val dateAwarded: String,
    @SerializedName("prizeAmount") val prizeAmount: Int,
    @SerializedName("laureates") val laureates: List<Laureate>?
)
data class Category(@SerializedName("en") val name: String)
data class CategoryFullName(@SerializedName("en") val fullName: String)
data class Laureate(
    @SerializedName("knownName") val knownName: KnownName?,
    @SerializedName("motivation") val motivation: Motivation?
)
data class KnownName(@SerializedName("en") val name: String)
data class Motivation(@SerializedName("en") val text: String)

// Retrofit Service
interface NobelApiService {
    @GET("nobelPrizes?limit=25&sort=desc")
    suspend fun getNobelPrizes(): NobelPrizesResponse
}

// ViewModel
class NobelViewModel : ViewModel() {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.nobelprize.org/2.1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val service = retrofit.create(NobelApiService::class.java)

    var prizes by mutableStateOf<List<NobelPrize>>(emptyList())
        private set

    init {
        fetchNobelPrizes()
    }

    private fun fetchNobelPrizes() {
        viewModelScope.launch {
            prizes = service.getNobelPrizes().nobelPrizes
        }
    }
}

// Main Activity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            NavHost(navController, startDestination = "home") {
                composable("home") { HomeScreen(navController) }
                composable("details") { DetailScreen(navController) }
            }
        }
    }
}

// Home Screen
@Composable
fun HomeScreen(navController: NavHostController, viewModel: NobelViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "Umer Haider - 301350936",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = Color(128, 0, 128),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn {
            items(viewModel.prizes) { prize ->
                NobelPrizeItem(prize, navController)
            }
        }
    }
}

@Composable
fun NobelPrizeItem(prize: NobelPrize, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable {
                val prizeJson = Gson().toJson(prize)
                navController.currentBackStackEntry?.savedStateHandle?.set("nobelPrizeJson", prizeJson)
                navController.navigate("details")
            }
            .background(Color.Green),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Year: ${prize.awardYear}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Category: ${prize.category.name}", fontSize = 16.sp)
        }
    }
}

@Composable
fun DetailScreen(navController: NavController) {
    val savedStateHandle = navController.previousBackStackEntry?.savedStateHandle
    val prizeJson = savedStateHandle?.get<String>("nobelPrizeJson")

    val prize: NobelPrize? = prizeJson?.let {
        val type = object : TypeToken<NobelPrize>() {}.type
        Gson().fromJson(it, type)
    }

    if (prize == null) {
        Text("Error: Unable to load prize details.")
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Card(modifier = Modifier.fillMaxWidth().padding(8.dp).background(Color.Green)) {
            Text(
                "The Nobel Prize in ${prize.category.name}",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.Black,
                modifier = Modifier.padding(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Date: ", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
        Text(prize.dateAwarded, fontSize = 18.sp, color = Color(128, 0, 128))
        Spacer(modifier = Modifier.height(4.dp))
        Text("Prize Amount: ", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
        Text(prize.prizeAmount.toString(), fontSize = 18.sp, color = Color(128, 0, 128))
        Spacer(modifier = Modifier.height(4.dp))
        Text("Laureates:", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
        prize.laureates?.forEach { laureate ->
            Text("• ${laureate.knownName?.name ?: "Unknown"}", fontSize = 18.sp, color = Color(128, 0, 128))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text("Motivation:", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
        val firstMotivation = prize.laureates?.firstOrNull()?.motivation?.text ?: "No motivation provided"
        Text("$firstMotivation", fontSize = 18.sp, color = Color(128, 0, 128))
    }
}
