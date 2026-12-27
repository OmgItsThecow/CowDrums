package com.cowdrums.data

import com.cowdrums.model.BuiltInKit
import com.cowdrums.model.DrumGenre
import com.cowdrums.model.DrumInstrument.*
import com.cowdrums.model.DrumPreset
import com.cowdrums.model.StepPattern.Companion.fromAscii
import com.cowdrums.model.TimeSignature

/**
 * 28 additional ready-to-play drum presets covering:
 * Indie Rock, Post-Punk, New Wave, Reggae, Ska, Ska Fusion, Rap, Psytrance, Progressive Trance, and Techno.
 */
internal object PresetLibraryPart3 {

    val presets: List<DrumPreset> = listOf(
        // ========================== INDIE ROCK (4) ==========================
        DrumPreset(
            id = "indie_rock_driving",
            name = "Indie Rock Driving",
            genre = DrumGenre.ROCK,
            bpm = 138,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Crisp Strokes / Arctic Monkeys style 8th-note indie rock pulse",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                SNARE to "....|X...|....|X...",
                CHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X..x|X...|X...",
                SNARE to "....|X...|....|X..g",
                CRASH to "X...|....|....|....",
                OHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|X...|x.x.|XXXX",
                LOW_TOM to "....|....|..x.|...."
            )
        ),
        DrumPreset(
            id = "indie_surf_garage",
            name = "Indie Surf & Garage",
            genre = DrumGenre.ROCK,
            bpm = 154,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Upbeat garage-rock tom & snare bounce with splashy hats",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|X...|....",
                SNARE to "....|X...|..x.|X...",
                CHH   to "X.x.|X.x.|X.x.|X...",
                OHH   to "....|....|....|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X.x.|....|X.x.|....",
                SNARE to "....|X...|....|X...",
                LOW_TOM to "x.x.|..x.|x.x.|..x.",
                CRASH to "X...|....|....|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X.x.|....|X.XX",
                MID_TOM to "....|....|xx..|....",
                LOW_TOM to "....|....|..xx|...."
            )
        ),
        DrumPreset(
            id = "indie_shoegaze",
            name = "Dream Pop / Shoegaze",
            genre = DrumGenre.ROCK,
            bpm = 114,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Washed-out booming room drums with hypnotic ride shimmer",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|X...|..x.",
                SNARE to "....|X...|....|X..g",
                RIDE  to "X.x.|X.x.|X.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X..x|..x.|X...|..x.",
                SNARE to "....|X...|....|X...",
                CRASH to "X...|....|X...|....",
                RIDE  to "x.x.|x.x.|x.x.|x.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|X...|....|x...",
                HIGH_TOM to "....|....|xx..|....",
                MID_TOM  to "....|....|..xx|....",
                LOW_TOM  to "....|....|....|.XXX"
            )
        ),
        DrumPreset(
            id = "indie_math_pocket",
            name = "Midwest Indie Groove",
            genre = DrumGenre.ROCK,
            bpm = 128,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Syncopated indie-rock kick & crisp ghost-note snare pocket",
            mainA = fromAscii(16,
                KICK  to "X..x|....|..X.|.x..",
                SNARE to "....|X..g|....|X.g.",
                CHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X..x|..x.|...x|....",
                SNARE to "....|X..g|.g..|X..g",
                RIDE  to "X.x.|X.x.|X.x.|X.x.",
                OHH   to "....|....|..x.|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|..x.|....|..x.",
                SNARE to "....|X...|gx..|X.X.",
                HIGH_TOM to "....|....|..x.|....",
                LOW_TOM  to "....|....|...x|...."
            )
        ),

        // ========================== POST-PUNK & NEW WAVE (6) ==========================
        DrumPreset(
            id = "postpunk_motorik",
            name = "Post-Punk Motorik",
            genre = DrumGenre.POST_PUNK,
            bpm = 146,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Joy Division / Interpol hypnotic driving 4/4 snare & floor-tom pulse",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                SNARE to "....|X...|....|X...",
                LOW_TOM to "x.x.|....|x.x.|....",
                CHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X..x|X...",
                SNARE to "....|X...|....|X...",
                HIGH_TOM to "....|..x.|....|..x.",
                LOW_TOM to "x...|....|x...|....",
                RIDE  to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|X...|X.x.|X.X.",
                LOW_TOM to "....|....|..x.|..XX"
            )
        ),
        DrumPreset(
            id = "postpunk_darkwave",
            name = "Darkwave / Goth Rock",
            genre = DrumGenre.POST_PUNK,
            bpm = 124,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Brooding Sisters of Mercy / Bauhaus steady snare & deep tom pulse",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|X...|....",
                SNARE to "....|X...|....|X...",
                CHH   to "xxxx|xxxx|xxxx|xxxx",
                LOW_TOM to "....|....|..x.|..x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X.x.|....",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|x...|....|x...",
                OHH   to "..x.|....|..x.|....",
                CHH   to "xx.x|xxxx|xx.x|xxxx"
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X...|....|X.X.",
                MID_TOM to "....|....|xx..|....",
                LOW_TOM to "....|....|..XX|...."
            )
        ),
        DrumPreset(
            id = "postpunk_coldwave",
            name = "Coldwave Synth Post-Punk",
            genre = DrumGenre.POST_PUNK,
            bpm = 134,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Molchat Doma / New Order crisp coldwave beat with snappy hats",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                SNARE to "....|X...|....|X...",
                CHH   to "x.x.|x...|x.x.|x...",
                OHH   to "....|..x.|....|..x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X..x|X...|X...",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|x...|....|x...",
                CHH   to "xxxx|xxxx|xxxx|xxxx"
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|X...|x.x.|XXXX"
            )
        ),
        DrumPreset(
            id = "newwave_80s_dance",
            name = "New Wave 80s Dance",
            genre = DrumGenre.POST_PUNK,
            bpm = 126,
            recommendedKit = BuiltInKit.SYNTHWAVE_80S,
            description = "Depeche Mode / Talking Heads punchy 80s new wave groove",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|X...|....",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|x...|....|x...",
                CHH   to "x.x.|x.x.|x.x.|x.x.",
                PERC  to "..x.|....|..x.|...."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|X...|....|X...",
                CHH   to "x..x|x..x|x..x|x..x",
                OHH   to "..x.|..x.|..x.|..x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|X...|....|....",
                HIGH_TOM to "....|..XX|....|....",
                MID_TOM  to "....|....|XX..|....",
                LOW_TOM  to "....|....|..XX|XX.."
            )
        ),
        DrumPreset(
            id = "newwave_offbeat",
            name = "New Wave Pop-Rock",
            genre = DrumGenre.POST_PUNK,
            bpm = 136,
            recommendedKit = BuiltInKit.SYNTHWAVE_80S,
            description = "Blondie / The Cars bright new-wave snare & energetic open hats",
            mainA = fromAscii(16,
                KICK  to "X...|....|X.x.|....",
                SNARE to "....|X...|....|X...",
                CHH   to "X.x.|X.x.|X.x.|X...",
                OHH   to "....|....|....|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X.x.|....",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|X...|....|X...",
                RIDE  to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X.x.|..x.|X.XX"
            )
        ),
        DrumPreset(
            id = "postpunk_dancepunk",
            name = "Dance-Punk Cowbell",
            genre = DrumGenre.POST_PUNK,
            bpm = 130,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Gang of Four / LCD Soundsystem angular disco-punk with cowbell",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                SNARE to "....|X...|....|X...",
                CHH   to "x...|x...|x...|x...",
                OHH   to "..X.|..X.|..X.|..X.",
                PERC  to "X..x|..x.|X..x|..x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X..x|X...",
                SNARE to "....|X..g|....|X..g",
                OHH   to "..X.|..X.|..X.|..X.",
                PERC  to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|X...|x.X.|XXXX",
                PERC  to "X.X.|....|....|...."
            )
        ),

        // ========================== REGGAE, SKA & SKA FUSION (7) ==========================
        DrumPreset(
            id = "reggae_steppers",
            name = "Roots Reggae Steppers",
            genre = DrumGenre.REGGAE_SKA,
            bpm = 136,
            swing = 0.22f,
            recommendedKit = BuiltInKit.REGGAE_DUB,
            description = "Militant four-on-the-floor Kingston steppers kick with beat-3 rimshot",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                RIM   to "....|....|X...|....",
                CHH   to "x.x.|X.x.|x.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X...|X..x",
                RIM   to "....|..g.|X...|....",
                SNARE to "....|....|x...|....",
                CHH   to "x.xx|X.x.|x..x|X.x.",
                OHH   to "....|....|..x.|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|....|X..x|x...",
                HIGH_TOM to "....|....|....|.xx.",
                LOW_TOM  to "....|....|....|...X"
            )
        ),
        DrumPreset(
            id = "reggae_rockers",
            name = "Reggae Rockers Groove",
            genre = DrumGenre.REGGAE_SKA,
            bpm = 78,
            swing = 0.24f,
            recommendedKit = BuiltInKit.REGGAE_DUB,
            description = "Sly & Robbie rockers pattern with heavy kick on 1 & 3 + cross-stick",
            mainA = fromAscii(16,
                KICK  to "X...|....|X...|..x.",
                RIM   to "....|....|X...|....",
                CHH   to "x.x.|X.x.|x.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X...|..x.",
                SNARE to "....|....|X...|....",
                RIM   to "....|..g.|....|..g.",
                CHH   to "x.xx|X.x.|x.xx|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|....|X.xx|....",
                MID_TOM to "....|....|....|xx..",
                LOW_TOM to "....|....|....|..XX"
            )
        ),
        DrumPreset(
            id = "reggae_dub_spacious",
            name = "Dub Reggae Deep",
            genre = DrumGenre.REGGAE_SKA,
            bpm = 72,
            swing = 0.20f,
            recommendedKit = BuiltInKit.REGGAE_DUB,
            description = "Deep hypnotic dub space with echoing rimshot & open-hat accents",
            mainA = fromAscii(16,
                KICK  to "....|....|X...|....",
                RIM   to "....|....|X...|..g.",
                CHH   to "x...|X.x.|x...|X...",
                OHH   to "....|....|....|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|....|X...|....",
                RIM   to "....|..x.|....|....",
                CHH   to "x.g.|X.x.|x.g.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "....|....|X...|....",
                SNARE to "....|..x.|X...|x.X.",
                HIGH_TOM to "....|....|..x.|...."
            )
        ),
        DrumPreset(
            id = "ska_traditional_60s",
            name = "Traditional 60s Ska",
            genre = DrumGenre.REGGAE_SKA,
            bpm = 122,
            timeSignature = TimeSignature.SIX_EIGHT,
            swing = 0f,
            recommendedKit = BuiltInKit.REGGAE_DUB,
            description = "Classic Skatalites triplet-swung off-beat ride & rimshot on 2 & 4",
            mainA = fromAscii(12,
                KICK  to "...|X..|...|X..",
                RIM   to "...|X..|...|X..",
                CHH   to "...|X..|...|X..",
                RIDE  to "x.x|X.x|x.x|X.x"
            ),
            varB = fromAscii(12,
                KICK  to "g..|X..|g..|X..",
                SNARE to "...|X.g|...|X.g",
                CHH   to "..x|X.x|..x|X.x"
            ),
            fill = fromAscii(12,
                KICK  to "...|X..|...|...",
                SNARE to "...|X.x|x.x|X.X",
                LOW_TOM to "...|...|...|..X"
            )
        ),
        DrumPreset(
            id = "ska_2tone_bounce",
            name = "2-Tone Ska Bounce",
            genre = DrumGenre.REGGAE_SKA,
            bpm = 156,
            recommendedKit = BuiltInKit.REGGAE_DUB,
            description = "The Specials / Madness energetic upbeat 2-Tone ska groove",
            mainA = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X...|....|X...",
                CHH   to "x...|x...|x...|x...",
                OHH   to "..X.|..X.|..X.|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X...|..x.",
                SNARE to "....|X...|....|X...",
                CHH   to "X.x.|X.x.|X.x.|X.x.",
                CRASH to "X...|....|....|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X...|..X.|XXXX"
            )
        ),
        DrumPreset(
            id = "ska_punk_thirdwave",
            name = "Ska Punk Third-Wave",
            genre = DrumGenre.REGGAE_SKA,
            bpm = 180,
            recommendedKit = BuiltInKit.ROCK_METAL,
            description = "Upbeat ska verse (Main A) switching into fast punk chorus (Var B)",
            mainA = fromAscii(16,
                KICK  to "X.x.|....|X.x.|..x.",
                SNARE to "....|X..g|....|X...",
                RIM   to "..x.|..x.|..x.|..x.",
                CHH   to "X.x.|X.x.|X.x.|X...",
                OHH   to "....|....|....|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X.x.|....",
                SNARE to "..X.|..X.|..X.|..X.",
                CRASH to "X...|....|X...|....",
                OHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X.X.|..X.|XXXX"
            )
        ),
        DrumPreset(
            id = "ska_fusion_groove",
            name = "Ska Fusion / Jazz-Ska",
            genre = DrumGenre.REGGAE_SKA,
            bpm = 142,
            swing = 0.16f,
            recommendedKit = BuiltInKit.REGGAE_DUB,
            description = "Syncopated ska-funk-latin fusion with ghost snares, cowbell & ride",
            mainA = fromAscii(16,
                KICK  to "X..x|....|X...|..x.",
                SNARE to "....|X..g|....|X..g",
                RIM   to "..x.|....|..x.|....",
                CHH   to "x.X.|x.X.|x.X.|x.X.",
                PERC  to "..x.|....|..x.|...."
            ),
            varB = fromAscii(16,
                KICK  to "X..x|..x.|X...|..x.",
                SNARE to "....|X..g|.g..|X..g",
                RIDE  to "x.X.|x.X.|x.X.|x.X.",
                LOW_TOM to "....|....|...x|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|..x.|....",
                SNARE to "....|X.gx|....|X...",
                HIGH_TOM to "....|....|xx..|....",
                MID_TOM  to "....|....|..xx|....",
                LOW_TOM  to "....|....|....|..XX"
            )
        ),

        // ========================== RAP / HIP-HOP EXPANSION (4) ==========================
        DrumPreset(
            id = "rap_eastcoast_hardcore",
            name = "East Coast Hardcore Rap",
            genre = DrumGenre.HIP_HOP,
            bpm = 93,
            swing = 0.30f,
            recommendedKit = BuiltInKit.BOOM_BAP,
            description = "Gritty Nas / Wu-Tang style hard-hitting rap bounce",
            mainA = fromAscii(16,
                KICK  to "X..x|....|X.x.|..x.",
                SNARE to "....|X...|....|X...",
                CHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X..x|...x|X.x.|..x.",
                SNARE to "....|X..g|....|X..g",
                CHH   to "X.x.|X.x.|X.x.|X...",
                OHH   to "....|....|....|..X."
            ),
            fill = fromAscii(16,
                KICK  to "X..x|....|X...|....",
                SNARE to "....|X...|..xx|X.XX"
            )
        ),
        DrumPreset(
            id = "rap_memphis_phonk",
            name = "Memphis Phonk Rap",
            genre = DrumGenre.HIP_HOP,
            bpm = 132,
            recommendedKit = BuiltInKit.TRAP_808,
            description = "Iconic 808 cowbell phonk groove with booming sub-kick & sharp hats",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|....|..x.",
                CLAP  to "....|....|X...|....",
                CHH   to "xxxx|x.xx|xxxx|x.xx",
                PERC  to "X..x|..x.|X..x|..x."
            ),
            varB = fromAscii(16,
                KICK  to "X..x|..x.|....|..x.",
                SNARE to "....|....|X...|....",
                CLAP  to "....|....|X...|....",
                CHH   to "xxxx|xxxx|xxxx|xxxx",
                PERC  to "X..x|..x.|.x.x|..x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|....|X.xx|XXXX",
                PERC  to "X.X.|....|....|...."
            )
        ),
        DrumPreset(
            id = "rap_southern_bounce",
            name = "Southern Bounce / Crunk",
            genre = DrumGenre.HIP_HOP,
            bpm = 98,
            recommendedKit = BuiltInKit.TRAP_808,
            description = "Heavy ATL 808 kick with rapid snare rolls & crisp hi-hats",
            mainA = fromAscii(16,
                KICK  to "X..x|..x.|X...|....",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|X...|....|X...",
                CHH   to "x.xx|x.xx|x.xx|x.xx"
            ),
            varB = fromAscii(16,
                KICK  to "X..x|..x.|X..x|....",
                SNARE to "....|X...|....|X.xx",
                CLAP  to "....|X...|....|X...",
                CHH   to "xxxx|xx.x|xxxx|xx.x",
                OHH   to "....|..x.|....|..x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|X...|xxxx|XXXX",
                CLAP  to "....|X...|....|X..."
            )
        ),
        DrumPreset(
            id = "rap_jazz_hop",
            name = "Jazz-Rap Golden Era",
            genre = DrumGenre.HIP_HOP,
            bpm = 88,
            swing = 0.36f,
            recommendedKit = BuiltInKit.BOOM_BAP,
            description = "Tribe Called Quest warm jazz-ride & swung boom-bap pocket",
            mainA = fromAscii(16,
                KICK  to "X...|...x|..X.|....",
                SNARE to "....|X...|....|X...",
                RIDE  to "X.x.|X.x.|X.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X..x|...x|..X.|.x..",
                RIM   to "....|..g.|....|..g.",
                SNARE to "....|X...|....|X...",
                RIDE  to "X.xx|X.x.|X.xx|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|..x.",
                SNARE to "....|X...|..gx|X.X.",
                RIDE  to "X.x.|....|....|...."
            )
        ),

        // ========================== PSYTRANCE, PROG TRANCE & TECHNO (7) ==========================
        DrumPreset(
            id = "psytrance_fullon",
            name = "Full-On Psytrance",
            genre = DrumGenre.EDM,
            bpm = 142,
            recommendedKit = BuiltInKit.TECHNO_PSY,
            description = "Relentless 142 BPM full-on psytrance with driving 16th hats & sharp off-beat open hat",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                SNARE to "....|X...|....|X...",
                CHH   to "xx.x|xx.x|xx.x|xx.x",
                OHH   to "..X.|..X.|..X.|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|x...|....|x...",
                CHH   to "xx.x|xx.x|xx.x|xx.x",
                OHH   to "..X.|..X.|..X.|..X.",
                PERC  to "...x|...g|...x|...g"
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|....|xxxx|XXXX",
                CLAP  to "....|X...|....|X..."
            )
        ),
        DrumPreset(
            id = "psytrance_dark_forest",
            name = "Dark / Forest Psytrance",
            genre = DrumGenre.EDM,
            bpm = 148,
            recommendedKit = BuiltInKit.TECHNO_PSY,
            description = "Fast 148 BPM hypnotic rolling percussion & tight sub kick",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                CHH   to "x.xx|x.xx|x.xx|x.xx",
                PERC  to "...x|..x.|...x|.x..",
                RIM   to "..g.|....|..g.|...."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                CLAP  to "....|X...|....|X...",
                OHH   to "..X.|..X.|..X.|..X.",
                CHH   to "xx.x|xx.x|xx.x|xx.x",
                PERC  to ".x.x|..x.|.x.x|..x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|X.X.|....",
                SNARE to "....|....|....|XXXX",
                HIGH_TOM to "....|....|xx..|...."
            )
        ),
        DrumPreset(
            id = "psytrance_progressive",
            name = "Progressive Psytrance",
            genre = DrumGenre.EDM,
            bpm = 136,
            recommendedKit = BuiltInKit.TECHNO_PSY,
            description = "Hypnotic 136 BPM prog-psy with bouncing low-tom groove & syncopated percussion",
            mainA = fromAscii(16,
                KICK    to "X...|X...|X...|X...",
                CLAP    to "....|X...|....|X...",
                CHH     to "...x|...x|...x|...x",
                OHH     to "..X.|..X.|..X.|..X.",
                LOW_TOM to "...X|....|..x.|...x",
                PERC    to ".g..|..g.|.x..|..g."
            ),
            varB = fromAscii(16,
                KICK    to "X...|X...|X...|X...",
                CLAP    to "....|X...|....|X...",
                CHH     to ".g.x|.g.x|.g.x|.g.x",
                OHH     to "..X.|..X.|..X.|..X.",
                LOW_TOM to "...X|..g.|..x.|...X",
                RIM     to "....|...g|....|...g",
                PERC    to ".x..|..x.|.x.g|..x."
            ),
            fill = fromAscii(16,
                KICK    to "X...|X...|....|....",
                LOW_TOM to "....|....|xx..|....",
                SNARE   to "....|....|..xx|XXXX",
                CLAP    to "....|X...|....|X..."
            )
        ),
        DrumPreset(
            id = "trance_progressive",
            name = "Progressive Trance",
            genre = DrumGenre.EDM,
            bpm = 130,
            recommendedKit = BuiltInKit.TR_909,
            description = "Airy 130 BPM 909 progressive trance pulse with spacious open hats & gentle ride",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                CLAP  to "....|X...|....|X...",
                CHH   to "x.x.|x...|x.x.|x...",
                OHH   to "....|..x.|....|..x.",
                RIDE  to "..g.|....|..g.|...."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                CLAP  to "....|X...|....|X...",
                CRASH to "X...|....|....|....",
                RIDE  to "..x.|..x.|..x.|..x.",
                CHH   to "x.x.|x...|x.x.|x...",
                OHH   to "....|..x.|....|..x.",
                RIM   to "...g|....|...g|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|X...|....",
                CLAP  to "....|X...|....|X...",
                SNARE to "....|....|..xx|xXXX"
            )
        ),
        DrumPreset(
            id = "techno_melodic",
            name = "Melodic Techno",
            genre = DrumGenre.EDM,
            bpm = 124,
            recommendedKit = BuiltInKit.TECHNO_PSY,
            description = "Deep Afterlife-style melodic techno with tight rim & rolling tom",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                CLAP  to "....|X...|....|X...",
                CHH   to "x...|x...|x...|x...",
                OHH   to "..X.|..X.|..X.|..X.",
                RIM   to "...g|....|...g|...."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                CLAP  to "....|X...|....|X...",
                CHH   to "xx.x|xx.x|xx.x|xx.x",
                OHH   to "..X.|..X.|..X.|..X.",
                LOW_TOM to "..x.|...x|..x.|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                LOW_TOM to "....|....|x.xx|X...",
                SNARE to "....|....|....|.XXX"
            )
        ),
        DrumPreset(
            id = "techno_industrial_hard",
            name = "Industrial Hard Techno",
            genre = DrumGenre.EDM,
            bpm = 144,
            recommendedKit = BuiltInKit.TECHNO_PSY,
            description = "Pounding Berlin warehouse hard techno with relentless metallic ride",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                OHH   to "..X.|..X.|..X.|..X.",
                RIDE  to "x.X.|x.X.|x.X.|x.X.",
                CHH   to "x..x|x..x|x..x|x..x"
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X...|X..x",
                CLAP  to "....|X...|....|X...",
                SNARE to "....|x...|....|x...",
                OHH   to "..X.|..X.|..X.|..X.",
                RIDE  to "X.X.|X.X.|X.X.|X.X."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|X.X.|XXXX",
                SNARE to "....|....|X.X.|XXXX"
            )
        ),
        DrumPreset(
            id = "techno_minimal_dub",
            name = "Minimal Dub Techno",
            genre = DrumGenre.EDM,
            bpm = 126,
            swing = 0.14f,
            recommendedKit = BuiltInKit.TECHNO_PSY,
            description = "Stripped-back hypnotic minimal dub techno with crisp 808 clicks",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                RIM   to "....|X...|....|X...",
                CHH   to "..x.|..x.|..x.|..x.",
                PERC  to "...g|....|..g.|...."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                CLAP  to "....|X...|....|X...",
                CHH   to "g..x|g.xx|g..x|g.xx",
                OHH   to "..x.|....|..x.|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                RIM   to "....|X...|x.x.|x.XX"
            )
        )
    )
}
