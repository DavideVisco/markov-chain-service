package davideviscogliosi.markovchainservice.service

import davideviscogliosi.markovchainservice.dto.MarkovAnalysisResult
import org.springframework.stereotype.Service
import kotlin.random.Random

@Service
class MarkovChainService {
    private val vowels = setOf('a', 'e', 'i', 'o', 'u', 'A', 'E', 'I', 'O', 'U')
    private val transitions = mutableMapOf<String, Int>()
    private val totalTransitions = mutableMapOf<String, Int>()
    private var probabilities: Map<String, Double>? = null

    private fun isVowel(char: Char): Boolean = char in vowels

    private fun classifyChar(char: Char): String? {
        return when {
            !char.isLetter() -> null
            isVowel(char) -> "V"
            else -> "C"
        }
    }

    fun analyzeText(text: String): MarkovAnalysisResult {
        transitions.clear()
        totalTransitions.clear()
        probabilities = null

        val cleanText = text.replace(Regex("[^a-zA-Z\\s]"), "")
        val words = cleanText.split(Regex("\\s+")).filter { it.isNotEmpty() }

        for (word in words) {
            if (word.length < 2) continue

            var prevType = classifyChar(word[0]) ?: continue

            for (i in 1 until word.length) {
                val currType = classifyChar(word[i]) ?: continue

                val transitionKey = "$prevType→$currType"
                transitions[transitionKey] = transitions.getOrDefault(transitionKey, 0) + 1
                totalTransitions[prevType] = totalTransitions.getOrDefault(prevType, 0) + 1

                prevType = currType
            }
        }

        calculateProbabilities()

        return MarkovAnalysisResult(
            transitionCounts = transitions.toMap(),
            transitionProbabilities = probabilities!!,
            totalWords = words.size,
            totalTransitions = totalTransitions.values.sum()
        )
    }

    private fun calculateProbabilities() {
        val probs = mutableMapOf<String, Double>()

        for (fromState in listOf("C", "V")) {
            val total = totalTransitions[fromState] ?: 0
            if (total == 0) continue

            for (toState in listOf("C", "V")) {
                val key = "$fromState→$toState"
                val count = transitions[key] ?: 0
                probs[key] = count.toDouble() / total
            }
        }

        probabilities = probs.toMap()
    }

    fun getTransitionProbabilities(): Map<String, Double> {
        return probabilities ?: emptyMap()
    }

    fun generateSequence(length: Int = 20, startState: String = "C"): String {
        val probs = probabilities ?: throw IllegalStateException("No analysis data available. Call analyzeText() first.")
        val sequence = mutableListOf(startState)
        var currentState = startState

        repeat(length - 1) {
            val cProb = probs["$currentState→C"] ?: 0.0
            val vProb = probs["$currentState→V"] ?: 0.0
            val totalProb = cProb + vProb

            val nextState = if (totalProb > 0 && Random.nextDouble() < cProb / totalProb) {
                "C"
            } else {
                "V"
            }

            sequence.add(nextState)
            currentState = nextState
        }

        return sequence.joinToString("")
    }

    fun generateMultipleSequences(count: Int, length: Int = 20, startState: String = "C"): List<String> {
        return (1..count).map { generateSequence(length, startState) }
    }
}
