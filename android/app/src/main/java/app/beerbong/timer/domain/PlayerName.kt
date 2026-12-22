package app.beerbong.timer.domain

const val LONGEST_PAYLOAD_NAME_BYTES = 12

enum class NameProblem { EMPTY, TAKEN_AFTER_SHORTENING }

fun payloadNameOf(name: String): String {
    val codePoints = name.codePoints().toArray()
    val byteCountsUpToEachCharacter = codePoints
        .map { String(Character.toChars(it)).toByteArray(Charsets.UTF_8).size }
        .runningReduce(Int::plus)
    val charactersThatFit = byteCountsUpToEachCharacter.count { it <= LONGEST_PAYLOAD_NAME_BYTES }
    return String(codePoints, 0, charactersThatFit)
}

fun cleanedPlayerName(typedName: String): String = typedName.trim()

fun problemOfNewPlayerName(typedName: String, existingNames: List<String>): NameProblem? {
    val newPayloadName = payloadNameOf(cleanedPlayerName(typedName))
    val nameIsTaken = existingNames.any { payloadNameOf(it) == newPayloadName }
    return when {
        newPayloadName.isEmpty() -> NameProblem.EMPTY
        nameIsTaken -> NameProblem.TAKEN_AFTER_SHORTENING
        else -> null
    }
}
