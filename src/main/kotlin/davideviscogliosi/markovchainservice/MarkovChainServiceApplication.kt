package davideviscogliosi.markovchainservice

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MarkovChainServiceApplication

fun main(args: Array<String>) {
    runApplication<MarkovChainServiceApplication>(*args)
}
