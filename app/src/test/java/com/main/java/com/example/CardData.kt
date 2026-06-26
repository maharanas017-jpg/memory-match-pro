package com.example

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.*

data class CardData(
    val id: Int,
    val icon: ImageVector,
    val color: Color,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
    val pairId: Int
)

fun generateCardsForLevel(level: Int): List<CardData> {
    val allIcons = listOf(
        Pair(Icons.Default.Pets, CardYellow),
        Pair(Icons.Default.Person, CardRed),
        Pair(Icons.Default.Woman, CardOrange),
        Pair(Icons.Default.ChildCare, CardGreen),
        Pair(Icons.Default.DirectionsBike, CardPink),
        Pair(Icons.Default.DirectionsCar, CardTeal),
        Pair(Icons.Default.DirectionsBoat, CardBlue),
        Pair(Icons.Default.Flight, CardPurple),
        Pair(Icons.Default.LocalPizza, CardYellow),
        Pair(Icons.Default.Fastfood, CardRed),
        Pair(Icons.Default.Cake, CardOrange),
        Pair(Icons.Default.SportsSoccer, CardGreen),
        Pair(Icons.Default.SportsBasketball, CardPink),
        Pair(Icons.Default.MusicNote, CardTeal),
        Pair(Icons.Default.AcUnit, CardBlue),
        Pair(Icons.Default.WbSunny, CardPurple),
        Pair(Icons.Default.NightsStay, CardYellow),
        Pair(Icons.Default.Umbrella, CardRed),
        Pair(Icons.Default.Eco, CardOrange),
        Pair(Icons.Default.Public, CardGreen),
        Pair(Icons.Default.ShoppingCart, CardBlue),
        Pair(Icons.Default.Build, CardOrange),
        Pair(Icons.Default.Favorite, CardRed),
        Pair(Icons.Default.Star, CardYellow)
    )

    // Fixed to 16 cards (8 pairs) for 4x4 grid
    val numPairs = 8
    
    val selectedIcons = allIcons.shuffled().take(numPairs)

    val cards = mutableListOf<CardData>()
    var idCounter = 0

    selectedIcons.forEachIndexed { index, pair ->
        cards.add(CardData(idCounter++, pair.first, pair.second, pairId = index))
        cards.add(CardData(idCounter++, pair.first, pair.second, pairId = index))
    }

    return cards.shuffled()
}
