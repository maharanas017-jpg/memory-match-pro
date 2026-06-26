package com.example

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("GamePrefs", Context.MODE_PRIVATE)

    private val _currentLevel = MutableStateFlow(prefs.getInt("currentLevel", 1))
    val currentLevel: StateFlow<Int> = _currentLevel.asStateFlow()

    private val _cards = MutableStateFlow(generateCardsForLevel(_currentLevel.value))
    val cards: StateFlow<List<CardData>> = _cards.asStateFlow()

    private val _moves = MutableStateFlow(0)
    val moves: StateFlow<Int> = _moves.asStateFlow()

    private val _matches = MutableStateFlow(0)
    val matches: StateFlow<Int> = _matches.asStateFlow()
    
    private val _pairsToMatch = MutableStateFlow(_cards.value.size / 2)
    val pairsToMatch: StateFlow<Int> = _pairsToMatch.asStateFlow()

    private val _isGameOver = MutableStateFlow(false)
    val isGameOver: StateFlow<Boolean> = _isGameOver.asStateFlow()
    
    private val _hasWon = MutableStateFlow(false)
    val hasWon: StateFlow<Boolean> = _hasWon.asStateFlow()

    private val _timeLeft = MutableStateFlow(60)
    val timeLeft: StateFlow<Int> = _timeLeft.asStateFlow()

    private var firstSelectedCardIndex: Int? = null
    private var isProcessing = false
    private var timerJob: Job? = null

    init {
        startGameTimer()
    }

    private fun calculateTimeForLevel(level: Int): Int {
        // Decrease time by 5 seconds per level, minimum 15 seconds
        return maxOf(15, 60 - (level - 1) * 5)
    }

    private fun startGameTimer() {
        timerJob?.cancel()
        _timeLeft.value = calculateTimeForLevel(_currentLevel.value)
        timerJob = viewModelScope.launch {
            while (_timeLeft.value > 0 && !_isGameOver.value) {
                delay(1000)
                _timeLeft.value -= 1
                if (_timeLeft.value <= 0) {
                    _isGameOver.value = true
                    _hasWon.value = false
                    SoundManager.playLose(viewModelScope)
                }
            }
        }
    }

    fun onCardClicked(index: Int) {
        if (isProcessing || _isGameOver.value) return
        
        val currentCards = _cards.value.toMutableList()
        val clickedCard = currentCards[index]

        // Ignore if already face up or matched
        if (clickedCard.isFaceUp || clickedCard.isMatched) return

        SoundManager.playFlip()

        // Flip the card
        currentCards[index] = clickedCard.copy(isFaceUp = true)
        _cards.value = currentCards

        if (firstSelectedCardIndex == null) {
            firstSelectedCardIndex = index
        } else {
            // Second card selected, process match
            val firstIndex = firstSelectedCardIndex!!
            val firstCard = currentCards[firstIndex]
            
            _moves.value += 1
            isProcessing = true

            if (firstCard.pairId == clickedCard.pairId) {
                // Match found
                SoundManager.playMatch(viewModelScope)
                _matches.value += 1
                currentCards[firstIndex] = firstCard.copy(isMatched = true, isFaceUp = true)
                currentCards[index] = clickedCard.copy(isMatched = true, isFaceUp = true)
                _cards.value = currentCards
                
                if (_matches.value == _pairsToMatch.value) {
                    _isGameOver.value = true
                    _hasWon.value = true
                    timerJob?.cancel()
                    SoundManager.playWin(viewModelScope)
                    val nextLevel = _currentLevel.value + 1
                    prefs.edit().putInt("currentLevel", nextLevel).apply()
                }
                
                firstSelectedCardIndex = null
                isProcessing = false
            } else {
                // No match, wait and flip back
                SoundManager.playMismatch(viewModelScope)
                viewModelScope.launch {
                    delay(1000)
                    val resetCards = _cards.value.toMutableList()
                    resetCards[firstIndex] = resetCards[firstIndex].copy(isFaceUp = false)
                    resetCards[index] = resetCards[index].copy(isFaceUp = false)
                    _cards.value = resetCards
                    
                    firstSelectedCardIndex = null
                    isProcessing = false
                }
            }
        }
    }

    fun nextLevel() {
        SoundManager.playClick()
        _currentLevel.value = prefs.getInt("currentLevel", 1)
        _cards.value = generateCardsForLevel(_currentLevel.value)
        _pairsToMatch.value = _cards.value.size / 2
        _moves.value = 0
        _matches.value = 0
        _isGameOver.value = false
        _hasWon.value = false
        firstSelectedCardIndex = null
        isProcessing = false
        startGameTimer()
    }

    fun restartGame() {
        SoundManager.playClick()
        _cards.value = generateCardsForLevel(_currentLevel.value)
        _pairsToMatch.value = _cards.value.size / 2
        _moves.value = 0
        _matches.value = 0
        _isGameOver.value = false
        _hasWon.value = false
        firstSelectedCardIndex = null
        isProcessing = false
        startGameTimer()
    }
}
