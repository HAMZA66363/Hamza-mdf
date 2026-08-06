package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiApiClient
import com.example.data.local.*
import com.example.data.repository.AiRepository
import com.example.data.repository.MdfRepository
import com.example.domain.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatMessage(
    val sender: String, // "USER" or "AI"
    val text: String,
    val bitmap: Bitmap? = null,
    val timestamp: Long = System.currentTimeMillis()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = MdfRepository(db.mdfDao())
    private val aiRepository = AiRepository()

    // Navigation State
    val currentRoute = MutableStateFlow("home")

    // Projects & Clients State
    val projects: StateFlow<List<ProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clients: StateFlow<List<ClientEntity>> = repository.allClients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val materials: StateFlow<List<MaterialItemEntity>> = repository.allMaterials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Assistant State
    val chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = "AI",
                text = "مرحباً بك في MDF Master AI! أنا مساعدك الذكي المتخصص في المطابخ والنجارة وتقطيع خشب MDF وبرمجة CNC. كيف يمكنني مساعدتك اليوم؟"
            )
        )
    )
    val isAiLoading = MutableStateFlow(false)

    // Kitchen Calculator State
    val calcRequest = MutableStateFlow(KitchenCalculationRequest())
    val calcBreakdown = calcRequest.map { KitchenCalculatorEngine.calculate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), KitchenCalculatorEngine.calculate(KitchenCalculationRequest()))

    // Cut List Optimizer State
    val partsToOptimize = MutableStateFlow<List<PartItem>>(
        listOf(
            PartItem("1", "جوانب خزانة سفلية", 720, 560, 4),
            PartItem("2", "قاع وسقف خزانة", 764, 560, 4),
            PartItem("3", "درف أبواب أبيض أكريليك", 716, 396, 4),
            PartItem("4", "رفوف داخلية", 764, 540, 2),
            PartItem("5", "واجهات أدراج", 176, 796, 3),
            PartItem("6", "ظهر خشب 4 مم", 716, 796, 2)
        )
    )

    val optimizationResult = MutableStateFlow<OptimizationResult?>(null)

    // 3D Kitchen Designer State
    val designerFinish = MutableStateFlow("أكريليك رمادي فاخر")
    val hasTallOven = MutableStateFlow(true)
    val hasIsland = MutableStateFlow(false)

    // CNC Parameters State
    val cncParams = MutableStateFlow(CncParameters())

    init {
        runOptimizer()
        seedInitialMaterialsIfEmpty()
    }

    fun navigateTo(route: String) {
        currentRoute.value = route
    }

    fun runOptimizer() {
        viewModelScope.launch {
            val res = CutListOptimizer.optimize(partsToOptimize.value)
            optimizationResult.value = res
        }
    }

    fun addPartToOptimize(name: String, length: Int, width: Int, quantity: Int) {
        val newList = partsToOptimize.value.toMutableList().apply {
            add(PartItem(id = System.currentTimeMillis().toString(), name = name, lengthMm = length, widthMm = width, quantity = quantity))
        }
        partsToOptimize.value = newList
        runOptimizer()
    }

    fun removePartFromOptimize(partId: String) {
        val newList = partsToOptimize.value.filterNot { it.id == partId }
        partsToOptimize.value = newList
        runOptimizer()
    }

    fun sendAiPrompt(prompt: String, bitmap: Bitmap? = null) {
        if (prompt.isBlank() && bitmap == null) return

        val userMsg = ChatMessage("USER", prompt, bitmap)
        chatMessages.value = chatMessages.value + userMsg
        isAiLoading.value = true

        viewModelScope.launch {
            val result = aiRepository.askAiAssistant(prompt, bitmap)
            isAiLoading.value = false
            result.onSuccess { responseText ->
                chatMessages.value = chatMessages.value + ChatMessage("AI", responseText)
            }.onFailure { err ->
                chatMessages.value = chatMessages.value + ChatMessage("AI", "خطأ: ${err.localizedMessage ?: "حدث خطأ غير متوقع."}")
            }
        }
    }

    fun saveNewProject(
        title: String,
        clientName: String,
        phone: String,
        finalPrice: Double,
        status: String
    ) {
        viewModelScope.launch {
            val proj = ProjectEntity(
                title = title,
                clientName = clientName,
                clientPhone = phone,
                status = status,
                finalPrice = finalPrice,
                totalCost = finalPrice * 0.7
            )
            repository.insertProject(proj)
        }
    }

    fun saveNewClient(name: String, phone: String, address: String) {
        viewModelScope.launch {
            val client = ClientEntity(name = name, phone = phone, address = address)
            repository.insertClient(client)
        }
    }

    fun saveNewMaterial(name: String, category: String, price: Double, stock: Int) {
        viewModelScope.launch {
            val mat = MaterialItemEntity(name = name, category = category, pricePerUnit = price, stockCount = stock)
            repository.insertMaterial(mat)
        }
    }

    private fun seedInitialMaterialsIfEmpty() {
        viewModelScope.launch {
            if (materials.value.isEmpty()) {
                repository.insertMaterial(MaterialItemEntity(name = "لوح MDF 18mm أبيض ميلامين", category = "ألواح MDF", pricePerUnit = 45.0, stockCount = 24))
                repository.insertMaterial(MaterialItemEntity(name = "لوح أكريليك رمادي لمعان عالي", category = "أكريليك", pricePerUnit = 75.0, stockCount = 12))
                repository.insertMaterial(MaterialItemEntity(name = "شريط PVC خشب جوز 2 مم", category = "PVC", pricePerUnit = 1.2, stockCount = 150))
                repository.insertMaterial(MaterialItemEntity(name = "مفصلة بلوم Blum Soft-Close 110", category = "إكسسوارات", pricePerUnit = 3.5, stockCount = 80))
                repository.insertMaterial(MaterialItemEntity(name = "سحاب درج هتيش Hettich Quadro 50cm", category = "إكسسوارات", pricePerUnit = 12.0, stockCount = 30))
            }
            if (projects.value.isEmpty()) {
                repository.insertProject(
                    ProjectEntity(
                        title = "مطبخ أكريليك رمادي حديث",
                        clientName = "المهندس أحمد خالد",
                        clientPhone = "0501234567",
                        status = "قيد التصنيع",
                        finalPrice = 3200.0,
                        totalCost = 2100.0
                    )
                )
                repository.insertProject(
                    ProjectEntity(
                        title = "خزانة ملابس MDF ميلامين أبيض",
                        clientName = "أبو محمد",
                        clientPhone = "0559876543",
                        status = "قيد التصميم",
                        finalPrice = 1850.0,
                        totalCost = 1200.0
                    )
                )
            }
        }
    }
}
