package org.isonos.mobile

val cMajorTestScale = ScaleDefinition(
    id = "c_major_test",
    name = "C major test scale",
    referenceFrequencyHz = 261.63,
    notes = listOf(
        ScaleNote(
            id = "zo_low",
            label = "ZO ↓",
            offsetCents = -100.0,
        ),
        ScaleNote(
            id = "ni",
            label = "NI",
            offsetCents = 0.0,
        ),
        ScaleNote(
            id = "pa",
            label = "PA",
            offsetCents = 200.0,
        ),
        ScaleNote(
            id = "vu",
            label = "VU",
            offsetCents = 400.0,
        ),
        ScaleNote(
            id = "ga",
            label = "GA",
            offsetCents = 500.0,
        ),
        ScaleNote(
            id = "di",
            label = "DI",
            offsetCents = 700.0,
        ),
        ScaleNote(
            id = "ke",
            label = "KE",
            offsetCents = 900.0,
        ),
        ScaleNote(
            id = "zo",
            label = "ZO",
            offsetCents = 1100.0,
        ),
        ScaleNote(
            id = "ni_high",
            label = "NI ↑",
            offsetCents = 1200.0,
        ),
    ),
)