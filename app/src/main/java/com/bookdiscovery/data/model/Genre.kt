package com.bookdiscovery.data.model

/**
 * @param id fixo: é o que fica salvo nas preferências, então não pode mudar.
 * @param label aparece no chip.
 * @param query vai para a busca (assunto em inglês, como no OpenLibrary).
 */
data class Genre(val id: String, val label: String, val query: String)

/**
 * Assuntos escolhidos testando a API: os genéricos ("technology", "history") trazem
 * romances que só citam o tema. "-subject:fiction" tira a ficção dos gêneros de não ficção.
 */
val ALL_GENRES = listOf(
    Genre("romance", "Romance", "subject:romance"),
    Genre("science_fiction", "Ficção científica", "subject:science_fiction"),
    Genre("fantasy", "Fantasia", "subject:fantasy"),
    Genre("brazilian_literature", "Literatura brasileira", "subject:\"brazilian literature\""),
    Genre("technology", "Tecnologia", "subject:\"information technology\""),
    Genre("programming", "Programação", "subject:\"computer programming\""),
    Genre("business", "Negócios", "subject:business -subject:fiction"),
    Genre("self_help", "Autoajuda", "subject:self-help"),
    Genre("history", "História", "subject:\"world history\""),
    Genre("biography", "Biografias", "subject:biography -subject:fiction"),
    Genre("thriller", "Suspense", "subject:thriller"),
    Genre("horror", "Terror", "subject:horror"),
    Genre("dystopia", "Distopia", "subject:dystopias"),
    Genre("poetry", "Poesia", "subject:poetry"),
    Genre("comics", "Quadrinhos", "subject:\"graphic novels\""),
)

/**
 * Uma busca só com todos os gêneros: "(subject:romance) OR (subject:horror)".
 * Os parênteses mantêm exclusões como "-subject:fiction" presas ao próprio gênero.
 */
fun List<Genre>.combinedQuery(): String =
    if (size == 1) single().query
    else joinToString(separator = " OR ", prefix = "(", postfix = ")") { "(${it.query})" }
