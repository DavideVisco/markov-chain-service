package davideviscogliosi.markovchainservice.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "markov")
data class MarkovChainConfig(
    var defaultSequenceLength: Int = 20,
    var maxSequenceLength: Int = 100,
    var maxSequenceCount: Int = 50
)