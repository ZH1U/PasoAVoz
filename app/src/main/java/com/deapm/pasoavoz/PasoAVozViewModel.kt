package com.deapm.pasoavoz

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.deapm.pasoavoz.data.AccountManager
import com.deapm.pasoavoz.data.Card
import com.deapm.pasoavoz.data.CardCodec
import com.deapm.pasoavoz.data.CardRepository
import com.deapm.pasoavoz.data.Category
import com.deapm.pasoavoz.data.ImageStore
import com.deapm.pasoavoz.data.UserPrefs
import com.deapm.pasoavoz.speech.SpeechManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** "Yo quiero agua": junta las palabras y deja la primera en mayúscula. */
fun phrase(words: List<String>): String =
    words.joinToString(" ").lowercase().replaceFirstChar { it.uppercase() }

data class AccountState(val loggedIn: Boolean, val email: String, val role: String)

// PATRÓN MVVM + OBSERVER: el ViewModel separa la lógica de la interfaz.
// La UI "observa" cada StateFlow y se redibuja sola cuando el valor cambia.
class PasoAVozViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = UserPrefs(app)                          // Java
    private val speech = SpeechManager(app, prefs.speechRate)   // Java
    private val accountManager = AccountManager(app)            // Java
    val repo: CardRepository = CardRepository.getInstance()     // Java (Singleton)

    // --- Tarjetas (editables por el usuario) ---
    private val _cards = MutableStateFlow(loadCards())
    val cards: StateFlow<List<Card>> = _cards

    private val _sentence = MutableStateFlow<List<Card>>(emptyList())
    val sentence: StateFlow<List<Card>> = _sentence

    private val _category = MutableStateFlow<Category?>(null)
    val category: StateFlow<Category?> = _category

    private val _contact = MutableStateFlow<String>(prefs.contact)
    val contact: StateFlow<String> = _contact

    private val _rate = MutableStateFlow(prefs.speechRate)
    val rate: StateFlow<Float> = _rate

    private val _dark = MutableStateFlow(prefs.isDarkMode)
    val dark: StateFlow<Boolean> = _dark

    private val _columns = MutableStateFlow(prefs.columns)
    val columns: StateFlow<Int> = _columns
    private val _animMode = MutableStateFlow(prefs.animMode)
    val animMode: StateFlow<Int> = _animMode

    // --- Terapeuta ---
    private fun decodeChallenges(s: String): List<List<String>> =
        s.lines().filter { it.isNotBlank() }.map { it.split("|") }

    private val _customChallenges = MutableStateFlow(decodeChallenges(prefs.challenges))
    val customChallenges: StateFlow<List<List<String>>> = _customChallenges

    private fun saveChallenges(list: List<List<String>>) {
        _customChallenges.value = list
        prefs.challenges = list.joinToString("\n") { it.joinToString("|") }
    }
    fun addChallenge(words: List<String>) = saveChallenges(_customChallenges.value + listOf(words))
    fun removeChallenge(i: Int) = saveChallenges(_customChallenges.value.filterIndexed { k, _ -> k != i })

    private val _notes = MutableStateFlow(prefs.notes)
    val notes: StateFlow<String> = _notes
    fun saveNotes(v: String) { _notes.value = v; prefs.notes = v }

    private val _doneCount = MutableStateFlow(prefs.doneCount)
    val doneCount: StateFlow<Int> = _doneCount
    fun registerDone() { _doneCount.value += 1; prefs.doneCount = _doneCount.value }
    fun resetProgress() { _doneCount.value = 0; prefs.doneCount = 0 }

    // --- Cuenta opcional (local) ---
    var chosenRole: String = "paciente"
    private val _account = MutableStateFlow(readAccount())
    val account: StateFlow<AccountState> = _account

    private fun loadCards(): List<Card> {
        val saved: List<Card> = CardCodec.decode(prefs.cardsData)
        return if (saved.isEmpty()) repo.defaultCards else saved
    }

    private fun commit(list: List<Card>) {
        _cards.value = list
        prefs.cardsData = CardCodec.encode(list)
        // mantiene la frase al día si se editó o borró una tarjeta
        _sentence.value = _sentence.value.mapNotNull { s -> list.find { it.id == s.id } }
    }

    private fun readAccount() =
        AccountState(accountManager.isLoggedIn, accountManager.email, accountManager.role)

    // --- Frase ---
    fun addWord(card: Card) {
        if (_sentence.value.size < 12) _sentence.value = _sentence.value + card
    }
    fun backspace() { _sentence.value = _sentence.value.dropLast(1) }
    fun clearSentence() { _sentence.value = emptyList() }
    fun speakSentence() = speech.speak(phrase(_sentence.value.map { it.text }))
    fun speak(text: String) = speech.speak(text)

    fun selectCategory(category: Category?) { _category.value = category }

    // --- Editor de tarjetas ---
    fun newId(): Int = (_cards.value.maxOfOrNull { it.id } ?: 0) + 1

    fun saveCard(card: Card, oldImage: String?) {
        if (!oldImage.isNullOrEmpty() && oldImage != card.imagePath) ImageStore.delete(oldImage)
        val list = _cards.value
        commit(
            if (list.any { it.id == card.id }) list.map { if (it.id == card.id) card else it }
            else list + card
        )
    }

    fun deleteCard(card: Card) {
        ImageStore.delete(card.imagePath)
        commit(_cards.value.filter { it.id != card.id })
    }

    fun resetCards() {
        _cards.value.forEach { ImageStore.delete(it.imagePath) }
        commit(repo.defaultCards)
    }

    fun importImage(uri: Uri): String = ImageStore.save(getApplication<Application>(), uri)
    fun discardImage(path: String) = ImageStore.delete(path)

    // --- Cuenta ---
    fun register(email: String, password: String): String? {
        val error = accountManager.register(email, password, chosenRole)
        if (error == null) _account.value = readAccount()
        return error
    }

    fun login(email: String, password: String): String? {
        val error = accountManager.login(email, password)
        if (error == null) _account.value = readAccount()
        return error
    }

    fun logout() {
        accountManager.logout()
        _account.value = readAccount()
    }

    // --- Ajustes ---
    fun saveContact(n: String) { _contact.value = n; prefs.contact = n }
    fun setRate(v: Float) { _rate.value = v; speech.setRate(v); prefs.speechRate = v }
    fun setDark(v: Boolean) { _dark.value = v; prefs.isDarkMode = v }
    fun setColumns(v: Int) { _columns.value = v; prefs.columns = v }
    fun setAnimMode(v: Int) { _animMode.value = v; prefs.animMode = v }

    override fun onCleared() {
        speech.shutdown()
        super.onCleared()
    }
}
