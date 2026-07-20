package br.com.gucalabs.arqhub

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform