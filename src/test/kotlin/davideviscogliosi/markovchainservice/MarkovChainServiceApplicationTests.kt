package davideviscogliosi.markovchainservice

import davideviscogliosi.markovchainservice.service.MarkovChainService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig

@SpringBootTest

@SpringJUnitConfig
class MarkovChainServiceTest {

    private val markovChainService = MarkovChainService()

    @Test
    fun `should analyze text and return correct probabilities`() {
        // Given
        val sampleText = "The cat sat on the mat"

        // When
        val result = markovChainService.analyzeText(sampleText)

        // Then
        assertNotNull(result)
        assertTrue(result.transitionCounts.isNotEmpty())
        assertTrue(result.transitionProbabilities.isNotEmpty())
        assertTrue(result.totalWords > 0)
        assertTrue(result.totalTransitions > 0)

        // Check that probabilities sum to 1 for each state
        val cProbSum = (result.transitionProbabilities["C→C"] ?: 0.0) +
                (result.transitionProbabilities["C→V"] ?: 0.0)
        val vProbSum = (result.transitionProbabilities["V→C"] ?: 0.0) +
                (result.transitionProbabilities["V→V"] ?: 0.0)

        assertEquals(1.0, cProbSum, 0.001)
        assertEquals(1.0, vProbSum, 0.001)
    }

    @Test
    fun `should generate sequence of correct length`() {
        // Given
        val sampleText = "Hello world this is a test"
        markovChainService.analyzeText(sampleText)

        // When
        val sequence = markovChainService.generateSequence(10, "C")

        // Then
        assertEquals(10, sequence.length)
        assertTrue(sequence.all { it == 'C' || it == 'V' })
    }

    @Test
    fun `should throw exception when generating sequence without analysis`() {
        // Given
        val freshService = MarkovChainService()

        // When & Then
        assertThrows(IllegalStateException::class.java) {
            freshService.generateSequence(5)
        }
    }

    @Test
    fun `should generate multiple sequences`() {
        // Given
        val sampleText = "The quick brown fox jumps over the lazy dog"
        markovChainService.analyzeText(sampleText)

        // When
        val sequences = markovChainService.generateMultipleSequences(5, 8, "C")

        // Then
        assertEquals(5, sequences.size)
        sequences.forEach { sequence ->
            assertEquals(8, sequence.length)
            assertTrue(sequence.all { it == 'C' || it == 'V' })
        }
    }
}