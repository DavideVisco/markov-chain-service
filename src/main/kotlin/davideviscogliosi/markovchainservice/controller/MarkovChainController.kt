package davideviscogliosi.markovchainservice.controller

import davideviscogliosi.markovchainservice.dto.AnalyzeTextRequest
import davideviscogliosi.markovchainservice.dto.GenerateSequenceRequest
import davideviscogliosi.markovchainservice.dto.MarkovAnalysisResult
import davideviscogliosi.markovchainservice.dto.SequenceResponse
import org.springframework.web.bind.annotation.*
import org.springframework.http.ResponseEntity
import davideviscogliosi.markovchainservice.service.MarkovChainService

@RestController
@RequestMapping("/api/markov")
class MarkovChainController(
    private val markovChainService: MarkovChainService
) {

    @PostMapping("/analyze")
    fun analyzeText(@RequestBody request: AnalyzeTextRequest): ResponseEntity<MarkovAnalysisResult> {
        val result = markovChainService.analyzeText(request.text)
        return ResponseEntity.ok(result)
    }

    @GetMapping("/probabilities")
    fun getTransitionProbabilities(): ResponseEntity<Map<String, Double>> {
        val probabilities = markovChainService.getTransitionProbabilities()
        return if (probabilities.isEmpty()) {
            ResponseEntity.badRequest().build()
        } else {
            ResponseEntity.ok(probabilities)
        }
    }

    @PostMapping("/generate")
    fun generateSequence(@RequestBody request: GenerateSequenceRequest): ResponseEntity<SequenceResponse> {
        return try {
            val sequences = if (request.count == 1) {
                listOf(markovChainService.generateSequence(request.length, request.startState))
            } else {
                markovChainService.generateMultipleSequences(request.count, request.length, request.startState)
            }
            ResponseEntity.ok(SequenceResponse(sequences))
        } catch (e: IllegalStateException) {
            ResponseEntity.badRequest().build()
        }
    }

    @GetMapping("/health")
    fun healthCheck(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf("status" to "healthy", "service" to "MarkovChainService"))
    }

    @GetMapping("/test")
    fun simpleTest(): String {
        return "Controller is working!"
    }
}
