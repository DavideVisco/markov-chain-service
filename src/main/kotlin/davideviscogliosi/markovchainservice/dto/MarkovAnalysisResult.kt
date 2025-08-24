package davideviscogliosi.markovchainservice.dto
data class MarkovAnalysisResult(
    val transitionCounts: Map<String, Int>,
    val transitionProbabilities: Map<String, Double>,
    val totalWords: Int,
    val totalTransitions: Int
)

data class AnalyzeTextRequest(
    val text: String
)

data class GenerateSequenceRequest(
    val length: Int = 20,
    val startState: String = "C",
    val count: Int = 1
)

data class SequenceResponse(
    val sequences: List<String>
)