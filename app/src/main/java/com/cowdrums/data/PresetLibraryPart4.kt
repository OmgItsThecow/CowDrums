package com.cowdrums.data

import com.cowdrums.model.BuiltInKit
import com.cowdrums.model.DrumGenre
import com.cowdrums.model.DrumInstrument.*
import com.cowdrums.model.DrumPreset
import com.cowdrums.model.StepPattern.Companion.fromAscii

/**
 * 16 new handcrafted presets for Indie Pop, Dream Pop, Synthwave, and Indie Rock.
 */
internal object PresetLibraryPart4 {

    val presets: List<DrumPreset> = listOf(
        // ========================== INDIE POP (4) ==========================
        DrumPreset(
            id = "indiepop_bedroom",
            name = "Bedroom Indie Pop",
            genre = DrumGenre.POP,
            subcategory = "Indie Pop",
            bpm = 125,
            swing = 0.04f,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "125 BPM indie-pop groove with syncopated kick, wood-rim/clap snap, choked open hats & short low-tom turnaround",
            mainA = fromAscii(16,
                KICK  to "X..x|..x.|..x.|X...",
                RIM   to "....|X...|....|X...",
                CHH   to "X.x.|x.x.|X.x.|x...",
                OHH   to "....|....|....|...x"
            ),
            varB = fromAscii(16,
                KICK  to "X..x|..x.|X.x.|X...",
                SNARE to "....|X...|....|X...",
                RIM   to "....|....|....|X...",
                CLAP  to "....|....|....|g...",
                CRASH to "X...|....|....|....",
                CHH   to "X.x.|x.x.|X.x.|x...",
                OHH   to "....|...x|....|...x",
                PERC  to "g.g.|g.g.|g.g.|g.g."
            ),
            fill = fromAscii(16,
                KICK    to "X..x|..x.|..x.|X...",
                SNARE   to "....|X...|....|....",
                CHH     to "X.x.|x.x.|X.x.|....",
                MID_TOM to "....|....|....|..x.",
                LOW_TOM to "....|....|....|...X"
            )
        ),
        DrumPreset(
            id = "indiepop_jangle",
            name = "Jangle Indie Pop",
            genre = DrumGenre.POP,
            subcategory = "Indie Pop",
            bpm = 134,
            recommendedKit = BuiltInKit.ACOUSTIC,
            description = "Alvvays / The Smiths bright driving indie-pop groove with shaker/perc",
            mainA = fromAscii(16,
                KICK  to "X...|....|X.x.|....",
                SNARE to "....|X...|....|X...",
                CHH   to "X.x.|X.x.|X.x.|X.x.",
                PERC  to "..x.|..x.|..x.|..x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X.x.|....",
                SNARE to "....|X...|....|X..g",
                RIDE  to "X.x.|X.x.|X.x.|X.x.",
                PERC  to "x.x.|x.x.|x.x.|x.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X...|..x.|X.XX",
                MID_TOM to "....|....|x...|...."
            )
        ),
        DrumPreset(
            id = "indiepop_electro",
            name = "Indie Electro-Pop",
            genre = DrumGenre.POP,
            subcategory = "Indie Pop",
            bpm = 120,
            recommendedKit = BuiltInKit.LINN_SYNTHWAVE,
            description = "Phoenix / MGMT punchy four-on-the-floor indie electro-pop",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                SNARE to "....|x...|....|x...",
                CLAP  to "....|X...|....|X...",
                CHH   to "x.x.|x.x.|x...|x.x.",
                OHH   to "....|....|..x.|...."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X...|X..x",
                CLAP  to "....|X...|....|X...",
                CHH   to "x..x|x.xx|x..x|x.x.",
                OHH   to "..x.|....|..x.|...X"
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|....|x.x.|XXXX",
                CLAP  to "....|X...|....|X..."
            )
        ),
        DrumPreset(
            id = "indiepop_dance_upbeat",
            name = "Upbeat Indie Dance-Pop",
            genre = DrumGenre.POP,
            subcategory = "Indie Pop",
            bpm = 128,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Two Door Cinema Club / Foster the People snappy upbeat indie pulse",
            mainA = fromAscii(16,
                KICK  to "X...|X..x|X...|X.x.",
                SNARE to "....|X...|..g.|X...",
                CLAP  to "....|x...|....|x...",
                CHH   to "X.xx|X.x.|X.xx|X...",
                OHH   to "....|....|....|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X..x|X...|X...",
                SNARE to "....|X...|....|X..g",
                CLAP  to "....|x...|....|x...",
                CHH   to "X.x.|X.x.|X.x.|X.x.",
                CRASH to "X...|....|....|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|X...|x.X.|X.XX",
                HIGH_TOM to "....|....|..x.|...."
            )
        ),

        // ========================== DREAM POP (4) ==========================
        DrumPreset(
            id = "dreampop_lush",
            name = "Lush Dream Pop",
            genre = DrumGenre.POP,
            subcategory = "Dream Pop",
            bpm = 102,
            recommendedKit = BuiltInKit.SYNTHWAVE_80S,
            description = "Beach House slow hypnotic ride & deep reverberant snare groove",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|X...|....",
                SNARE to "....|X...|....|X...",
                RIDE  to "x.x.|x.x.|x.x.|x.x."
            ),
            varB = fromAscii(16,
                KICK  to "X..x|....|X...|..x.",
                SNARE to "....|X..g|....|X...",
                CRASH to "X...|....|....|....",
                RIDE  to "X.x.|x.x.|X.x.|x.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|X...|....|x...",
                MID_TOM to "....|....|x.x.|....",
                LOW_TOM to "....|....|....|..XX"
            )
        ),
        DrumPreset(
            id = "dreampop_cocteau",
            name = "Cocteau 80s Dream Pop",
            genre = DrumGenre.POP,
            subcategory = "Dream Pop",
            bpm = 118,
            recommendedKit = BuiltInKit.SYNTHWAVE_80S,
            description = "Cocteau Twins / Chromatics shimmering vintage drum-machine dream pop",
            mainA = fromAscii(16,
                KICK  to "X...|....|X..x|....",
                RIM   to "....|X...|....|X...",
                CHH   to "x.x.|x...|x.x.|x...",
                OHH   to "....|..x.|....|..x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X..x|....",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|x...|....|x...",
                CHH   to "xxxx|xxxx|xxxx|xxxx"
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                RIM   to "....|X...|....|....",
                HIGH_TOM to "....|....|x.x.|....",
                LOW_TOM  to "....|....|....|x.X."
            )
        ),
        DrumPreset(
            id = "dreampop_slowcore",
            name = "Ethereal Slowcore",
            genre = DrumGenre.POP,
            subcategory = "Dream Pop",
            bpm = 82,
            swing = 0.18f,
            recommendedKit = BuiltInKit.BRUSH,
            description = "Cigarettes After Sex / Mazzy Star soft brushed-snare dream sway",
            mainA = fromAscii(16,
                KICK  to "X...|....|..x.|....",
                SNARE to "....|x...|....|x...",
                RIDE  to "x.g.|x.g.|x.g.|x.g."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..g.|..x.|....",
                SNARE to "....|X..g|....|X...",
                RIDE  to "x.x.|x.x.|x.x.|x.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|x...|..g.|x.x.",
                LOW_TOM to "....|....|....|...x"
            )
        ),
        DrumPreset(
            id = "dreampop_shoegaze_swell",
            name = "Hazy Shoegaze Swell",
            genre = DrumGenre.POP,
            subcategory = "Dream Pop",
            bpm = 126,
            recommendedKit = BuiltInKit.SYNTHWAVE_80S,
            description = "Slowdive / MBV driving floor-tom & cymbal wall-of-sound groove",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X..x|....",
                SNARE to "....|X...|....|X...",
                LOW_TOM to "x.x.|..x.|x.x.|..x.",
                OHH   to "X...|X...|X...|X..."
            ),
            varB = fromAscii(16,
                KICK  to "X.x.|....|X.x.|..x.",
                SNARE to "....|X...|....|X...",
                CRASH to "X...|....|X...|....",
                RIDE  to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|X...|X.x.|....",
                LOW_TOM to "....|....|....|XXXX"
            )
        ),

        // ========================== SYNTHWAVE (4) ==========================
        DrumPreset(
            id = "synthwave_outrun",
            name = "Outrun Night Drive",
            genre = DrumGenre.POP,
            subcategory = "Synthwave",
            bpm = 118,
            recommendedKit = BuiltInKit.SYNTHWAVE_80S,
            description = "Kavinsky / The Midnight driving 80s neon highway beat with big tom fills",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|x...|....|x...",
                CHH   to "x.x.|x.x.|x.x.|x.x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X..x|X...|X...",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|X...|....|X...",
                CHH   to "xx.x|xxxx|xx.x|xxxx",
                OHH   to "..x.|....|..x.|...."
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
            id = "synthwave_darksynth",
            name = "Darksynth Cyberpunk",
            genre = DrumGenre.POP,
            subcategory = "Synthwave",
            bpm = 132,
            recommendedKit = BuiltInKit.SYNTHWAVE_80S,
            description = "Carpenter Brut / Perturbator heavy pounding industrial synthwave",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X..x|X...",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|X...|....|X...",
                OHH   to "..X.|..X.|..X.|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X.x.|X...|X.x.|X..x",
                SNARE to "....|X...|....|X...",
                CRASH to "X...|....|X...|....",
                CHH   to "xxxx|xxxx|xxxx|xxxx"
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|X...|X.X.|XXXX",
                LOW_TOM to "....|....|..X.|...."
            )
        ),
        DrumPreset(
            id = "synthwave_chillwave",
            name = "Chillwave Sunset",
            genre = DrumGenre.POP,
            subcategory = "Synthwave",
            bpm = 96,
            swing = 0.16f,
            recommendedKit = BuiltInKit.SYNTHWAVE_80S,
            description = "Home / Tycho warm nostalgic VHS sunset electronic groove",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|X...|....",
                SNARE to "....|X...|....|X...",
                CHH   to "x.x.|x.x.|x.x.|x.x.",
                PERC  to "....|..g.|....|..g."
            ),
            varB = fromAscii(16,
                KICK  to "X..x|....|X...|..x.",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|x...|....|x...",
                CHH   to "x.xx|x.x.|x..x|x.x.",
                OHH   to "....|....|..x.|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|X...|..x.|x.X.",
                HIGH_TOM to "....|....|x...|....",
                LOW_TOM  to "....|....|....|..x."
            )
        ),
        DrumPreset(
            id = "synthwave_retrowave",
            name = "Retrowave Arcade",
            genre = DrumGenre.POP,
            subcategory = "Synthwave",
            bpm = 124,
            recommendedKit = BuiltInKit.SYNTHWAVE_80S,
            description = "Upbeat 80s arcade retrowave with snappy claps & cowbell accents",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                CLAP  to "....|X...|....|X...",
                CHH   to "x.xx|x.xx|x.xx|x.xx",
                PERC  to "..x.|....|..x.|...."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X...|X..x",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|X...|....|X...",
                OHH   to "..X.|..X.|..X.|..X.",
                PERC  to "x...|..x.|x...|..x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                HIGH_TOM to "....|....|XX..|....",
                MID_TOM  to "....|....|..XX|....",
                LOW_TOM  to "....|....|....|XXXX"
            )
        ),

        // ========================== INDIE ROCK / GENERAL EXPANSION (4) ==========================
        DrumPreset(
            id = "indie_folk_stomp",
            name = "Indie Folk Stomp",
            genre = DrumGenre.ROCK,
            subcategory = "Indie Rock",
            bpm = 116,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Mumford / Fleet Foxes acoustic kick stomp with rimshot & shaker",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                RIM   to "....|X...|....|X...",
                PERC  to "x.x.|X.x.|x.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X..x|X...",
                SNARE to "....|X...|....|X...",
                LOW_TOM to "X...|..x.|X...|..x.",
                PERC  to "xxxx|xxxx|xxxx|xxxx"
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|X...|x.x.|XXXX"
            )
        ),
        DrumPreset(
            id = "indie_post_rock",
            name = "Post-Rock Crescendo",
            genre = DrumGenre.ROCK,
            subcategory = "Indie Rock",
            bpm = 108,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Explosions in the Sky / Mogwai rolling floor-tom & cymbal swell",
            mainA = fromAscii(16,
                KICK  to "X...|....|X..x|....",
                SNARE to "....|X..g|....|X..g",
                LOW_TOM to "x.x.|x.x.|x.x.|x.x.",
                RIDE  to "X...|X...|X...|X..."
            ),
            varB = fromAscii(16,
                KICK  to "X.x.|..x.|X.x.|..x.",
                SNARE to "....|X...|....|X...",
                CRASH to "X...|....|X...|....",
                RIDE  to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X.xx|....|XXXX",
                LOW_TOM to "....|....|XXXX|...."
            )
        ),
        DrumPreset(
            id = "indie_slacker_lofi",
            name = "Slacker Indie Rock",
            genre = DrumGenre.ROCK,
            subcategory = "Indie Rock",
            bpm = 104,
            swing = 0.24f,
            recommendedKit = BuiltInKit.LOFI,
            description = "Mac DeMarco / Pavement swung laid-back lo-fi indie groove",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|X...|....",
                SNARE to "....|X...|....|X...",
                CHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X..x|....",
                SNARE to "....|X..g|....|X..g",
                CHH   to "X.x.|X.x.|X.x.|X...",
                OHH   to "....|....|....|..x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|X...|..x.|x.X.",
                LOW_TOM to "....|....|....|..x."
            )
        ),
        DrumPreset(
            id = "indie_britpop_anthem",
            name = "Britpop Indie Anthem",
            genre = DrumGenre.ROCK,
            subcategory = "Indie Rock",
            bpm = 122,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Oasis / Blur big swaggering 90s indie-rock groove with open hats",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|X.x.|....",
                SNARE to "....|X...|....|X...",
                CHH   to "X.x.|X.x.|X.x.|X...",
                OHH   to "....|....|....|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X.x.|..x.",
                SNARE to "....|X...|....|X...",
                CRASH to "X...|....|....|....",
                OHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X.x.|X...|....",
                MID_TOM to "....|....|..xx|....",
                LOW_TOM to "....|....|....|XXXX"
            )
        ),

        // ========================== GENRE ACCURACY EXPANSION (5 -> 100 TOTAL) ==========================
        DrumPreset(
            id = "rock_texas_shuffle",
            name = "Texas Blues Shuffle (12/8)",
            genre = DrumGenre.ROCK,
            subcategory = "Classic & Hard",
            bpm = 122,
            timeSignature = com.cowdrums.model.TimeSignature.SIX_EIGHT,
            recommendedKit = BuiltInKit.ROOM,
            description = "Stevie Ray Vaughan / ZZ Top driving 12/8 triplet shuffle with snare ghost roll",
            mainA = fromAscii(12,
                KICK  to "X..|..x|X..|..x",
                SNARE to "..g|X.g|..g|X.g",
                RIDE  to "X.x|X.x|X.x|X.x"
            ),
            varB = fromAscii(12,
                KICK  to "X.x|..x|X.x|..x",
                SNARE to "..g|X.g|..g|X.g",
                CRASH to "X..|...|...|...",
                OHH   to "X.x|X.x|X.x|X.x"
            ),
            fill = fromAscii(12,
                KICK  to "X..|...|...|...",
                SNARE to "...|X.x|X.x|...",
                HIGH_TOM to "...|...|...|x..",
                MID_TOM  to "...|...|...|.x.",
                LOW_TOM  to "...|...|...|..X"
            )
        ),
        DrumPreset(
            id = "rock_tresillo_blues",
            name = "Tresillo Blues-Rock",
            genre = DrumGenre.ROCK,
            subcategory = "Classic & Hard",
            bpm = 114,
            swing = 0.22f,
            recommendedKit = BuiltInKit.ROOM,
            description = "Authentic 3-3-2 Tresillo / Bo Diddley swagger (Black Keys / Rolling Stones)",
            mainA = fromAscii(16,
                KICK  to "X..X|..X.|X..X|..X.",
                SNARE to "....|X...|....|X...",
                LOW_TOM to "...x|..x.|...x|..x.",
                CHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X..X|..X.|X..X|..X.",
                SNARE to "....|X..g|....|X..g",
                CRASH to "X...|....|X...|....",
                RIDE  to "X..x|..x.|X..x|..x.",
                LOW_TOM to "...x|..x.|...x|..x."
            ),
            fill = fromAscii(16,
                KICK  to "X..X|....|....|....",
                SNARE to "....|X..X|..X.|XXXX",
                LOW_TOM to "....|....|...x|...."
            )
        ),
        DrumPreset(
            id = "postpunk_transmission",
            name = "Post-Punk Driving 8ths",
            genre = DrumGenre.ROCK,
            subcategory = "Post-Punk",
            bpm = 152,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Joy Division / The Cure urgent dry 8th-note snare & floor-tom post-punk",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|X.x.|....",
                SNARE to "....|X...|....|X...",
                CHH   to "X.x.|X.x.|X.x.|X.x.",
                LOW_TOM to "....|....|..x.|...."
            ),
            varB = fromAscii(16,
                KICK  to "X.x.|....|X.x.|..x.",
                SNARE to "....|X...|....|X...",
                HIGH_TOM to "....|..x.|....|..x.",
                LOW_TOM to "x...|....|x...|....",
                OHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X.x.|X.x.|XXXX"
            )
        ),
        DrumPreset(
            id = "indie_garage_revival",
            name = "2000s Garage Indie",
            genre = DrumGenre.ROCK,
            subcategory = "Indie Rock",
            bpm = 144,
            recommendedKit = BuiltInKit.INDIE_GARAGE,
            description = "Strokes / Franz Ferdinand tight dry snare & syncopated kick pickups",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|..X.|....",
                SNARE to "....|X...|....|X...",
                CHH   to "X.x.|X.x.|X.x.|X.x."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|..X.|.x..",
                SNARE to "....|X...|....|X..g",
                CRASH to "X...|....|....|....",
                RIDE  to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|X...|....",
                SNARE to "....|X...|..x.|X.XX",
                MID_TOM to "....|....|x...|....",
                LOW_TOM to "....|....|...x|...."
            )
        ),
        DrumPreset(
            id = "ska_rocksteady_authentic",
            name = "Jamaican Rocksteady Ska",
            genre = DrumGenre.REGGAE_SKA,
            subcategory = "Ska",
            bpm = 134,
            swing = 0.28f,
            recommendedKit = BuiltInKit.REGGAE_DUB,
            description = "Authentic off-beat open hi-hat bark with cross-stick rimshot & horn-hit chorus",
            mainA = fromAscii(16,
                KICK  to "X...|....|X...|....",
                RIM   to "....|X...|....|X...",
                CHH   to "x...|x...|x...|x...",
                OHH   to "..X.|..X.|..X.|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X..x|....|X...|..x.",
                SNARE to "....|X...|....|X..g",
                RIM   to "..x.|....|..x.|....",
                OHH   to "..X.|..X.|..X.|..X."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|X..x|..x.|....",
                HIGH_TOM to "....|....|x...|x...",
                MID_TOM  to "....|....|...x|..x.",
                LOW_TOM  to "....|....|....|...X"
            )
        ),
        DrumPreset(
            id = "synthwave_midnight_drive",
            name = "Midnight Outrun Drive",
            genre = DrumGenre.EDM,
            subcategory = "Synthwave",
            bpm = 118,
            recommendedKit = BuiltInKit.LINN_SYNTHWAVE,
            description = "Kavinsky / The Midnight driving 4-on-the-floor LinnDrum groove with gated snare & Simmons tom cascade",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X...|X...",
                SNARE to "....|X...|....|X...",
                CHH   to "x.xx|x.xx|x.xx|x.x.",
                OHH   to "....|....|....|...X"
            ),
            varB = fromAscii(16,
                KICK  to "X...|X...|X..x|X...",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|X...|....|X...",
                CRASH to "X...|....|....|....",
                CHH   to "xxxx|xxxx|xxxx|xx..",
                OHH   to "....|....|....|..X.",
                PERC  to "..x.|....|..x.|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                SNARE to "....|X...|....|....",
                HIGH_TOM to "....|..XX|....|....",
                MID_TOM  to "....|....|XX..|....",
                LOW_TOM  to "....|....|..XX|X.X.",
                CRASH to "....|....|....|...X"
            )
        ),
        DrumPreset(
            id = "synthwave_neon_ballad",
            name = "Neon 80s Power Ballad",
            genre = DrumGenre.POP,
            subcategory = "Synthwave",
            bpm = 92,
            recommendedKit = BuiltInKit.LINN_SYNTHWAVE,
            description = "Spacious Timecop1983 / Drive slow-burn ballad with huge gated snare & dramatic 80s tom cascade",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|..X.|....",
                SNARE to "....|X...|....|X...",
                CHH   to "x.x.|x.x.|x.x.|x.x.",
                RIM   to "....|....|....|..g."
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X.X.|..x.",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|x...|....|x...",
                CRASH to "X...|....|....|....",
                RIDE  to "X.x.|X.x.|X.x.|X.x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|....|....|....",
                HIGH_TOM to "....|XX..|....|....",
                MID_TOM  to "....|..XX|XX..|....",
                LOW_TOM  to "....|....|..XX|X.X.",
                SNARE to "....|....|....|...X"
            )
        ),
        DrumPreset(
            id = "synthwave_cyber_arp",
            name = "Cyberpunk Electro Pulse",
            genre = DrumGenre.EDM,
            subcategory = "Synthwave",
            bpm = 128,
            recommendedKit = BuiltInKit.LINN_SYNTHWAVE,
            description = "Carpenter Brut / Perturbator darksynth punch with stacked snare/clap, off-beat hats & cowbell arp",
            mainA = fromAscii(16,
                KICK  to "X...|X...|X..x|X...",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|X...|....|X...",
                CHH   to "x...|x...|x...|x...",
                OHH   to "..X.|..X.|..X.|..X."
            ),
            varB = fromAscii(16,
                KICK  to "X..x|X...|X..x|X.x.",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|X...|....|X...",
                CRASH to "X...|....|....|....",
                OHH   to "..X.|..X.|..X.|..X.",
                PERC  to "x.x.|..x.|x.x.|..x."
            ),
            fill = fromAscii(16,
                KICK  to "X...|X...|....|....",
                SNARE to "....|....|X.XX|....",
                HIGH_TOM to "....|....|....|XX..",
                LOW_TOM  to "....|....|....|..XX",
                CLAP  to "....|X...|....|...X"
            )
        ),
        DrumPreset(
            id = "synthwave_miami_vice",
            name = "Miami Vice Italo-Synth",
            genre = DrumGenre.POP,
            subcategory = "Synthwave",
            bpm = 112,
            recommendedKit = BuiltInKit.LINN_SYNTHWAVE,
            description = "Jan Hammer / Italo-Disco boogie synthwave with syncopated kick, snappy clap & Simmons tom accents",
            mainA = fromAscii(16,
                KICK  to "X...|..x.|X...|..x.",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|x...|....|x...",
                CHH   to "x.xx|x.xx|x.xx|x.x.",
                OHH   to "....|....|....|...X"
            ),
            varB = fromAscii(16,
                KICK  to "X...|..x.|X.x.|..x.",
                SNARE to "....|X...|....|X...",
                CLAP  to "....|X...|....|X...",
                CHH   to "xxxx|xxxx|xxxx|xxxx",
                MID_TOM to "....|....|...x|....",
                LOW_TOM to "....|....|....|..x.",
                PERC  to "..x.|....|..x.|...."
            ),
            fill = fromAscii(16,
                KICK  to "X...|..x.|....|....",
                SNARE to "....|X...|x.x.|....",
                HIGH_TOM to "....|....|..x.|x...",
                MID_TOM  to "....|....|...x|..x.",
                LOW_TOM  to "....|....|....|...X"
            )
        )
    )
}
