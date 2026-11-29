package org.isonos.mobile

import kotlin.math.pow

data class ScaleNote(
    val id: String,
    val label: String,
    val offsetCents: Double,
) {
    init {
        require(id.isNotBlank()) {"A scale note must have an ID!"}
        require(label.isNotBlank()) {"A scale note must have a label!"}
        require(offsetCents.isFinite()) {"The pitch offset must be finite!"}
    }
}

data class ScaleDefinition(
    val id: String,
    val name: String,
    val referenceFrequencyHz: Double,
    val notes: List<ScaleNote>,
) {
    init {
        require(id.isNotBlank()) {"A scale must have an ID!"}
        require(name.isNotBlank()) {"A scale must have an name!"}
        require(referenceFrequencyHz > 0.0 && referenceFrequencyHz.isFinite()) {"Reference freq must be a positive, finite value!"}
        require(notes.isNotEmpty()) {"A scale must contain at least 1 note!"}
        require(notes.map {it.id}.toSet().size == notes.size) {"Scale note IDs must be unique!"} //check for any similar ids in notes
    }

    fun frequencyHzFor(note: ScaleNote): Double {
        require(note in notes) {"This note does not belong to the scale!"}

        return referenceFrequencyHz * 2.0.pow(note.offsetCents / 1200.0)
    }
}