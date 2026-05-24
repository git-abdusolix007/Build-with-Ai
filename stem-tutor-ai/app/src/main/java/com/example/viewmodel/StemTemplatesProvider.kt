package com.example.viewmodel

import androidx.compose.ui.graphics.Color

object StemTemplatesProvider {
    val templates = listOf(
        StemTemplate(
            id = "math_taylor",
            title = "Math: Taylor Limit Error",
            subject = "Math",
            topic = "Limits & Series",
            question = "Evaluate the limit as x approaches 0 of (sin(x) - x) / x^3 without using L'Hôpital's Rule.",
            detailInstructions = "Select this preset to evaluate a student's limit expansion containing a classic Taylor series sign error in the expansion of sin(x).",
            initialStrokes = createMathStrokes()
        ),
        StemTemplate(
            id = "physics_incline",
            title = "Physics: Incline Inversion",
            subject = "Physics",
            topic = "Mechanics / Inclines",
            question = "A 5 kg block is placed on a frictionless incline plane tilted at 30 degrees. Solve for the acceleration of the block down the ramp. (g = 9.8 m/s^2)",
            detailInstructions = "Select this preset to evaluate a classic physics error where the student projects gravity along the ramp using cosine instead of sine: a = g * cos(30°).",
            initialStrokes = createPhysicsStrokes()
        ),
        StemTemplate(
            id = "chemistry_combustion",
            title = "Chemistry: Unbalanced Stoichiometry",
            subject = "Chemistry",
            topic = "Stoichiometry",
            question = "Balance the equation Fe + O2 -> Fe2O3. How many moles of O2 react perfectly with 4.0 moles of Fe?",
            detailInstructions = "Select this preset to analyze a chemistry solution where the student balance process fails to conserve oxygen atoms, leading to incorrect molar ratios.",
            initialStrokes = createChemistryStrokes()
        )
    )

    private fun createMathStrokes(): List<DrawingStroke> {
        val strokes = mutableListOf<DrawingStroke>()
        
        // Let's write "lim x->0 (sin x - x) / x^3"
        // Fraction line
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(40f, 100f), DrawingPoint(360f, 100f)),
            color = Color.White,
            width = 5f
        ))
        // "sin x - x" numerator
        strokes.add(DrawingStroke( // s
            points = listOf(DrawingPoint(60f, 75f), DrawingPoint(68f, 70f), DrawingPoint(75f, 75f), DrawingPoint(65f, 85f), DrawingPoint(75f, 85f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke( // i
            points = listOf(DrawingPoint(85f, 73f), DrawingPoint(85f, 85f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke( // n
            points = listOf(DrawingPoint(98f, 75f), DrawingPoint(98f, 85f), DrawingPoint(98f, 75f), DrawingPoint(108f, 75f), DrawingPoint(108f, 85f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke( // x
            points = listOf(DrawingPoint(120f, 73f), DrawingPoint(135f, 87f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke( // x pt 2
            points = listOf(DrawingPoint(135f, 73f), DrawingPoint(120f, 87f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke( // -
            points = listOf(DrawingPoint(150f, 80f), DrawingPoint(165f, 80f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke( // x 2
            points = listOf(DrawingPoint(180f, 73f), DrawingPoint(195f, 87f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke( // x 2 pt 2
            points = listOf(DrawingPoint(195f, 73f), DrawingPoint(180f, 87f)),
            color = Color.White
        ))

        // "x^3" denominator
        strokes.add(DrawingStroke( // x
            points = listOf(DrawingPoint(180f, 115f), DrawingPoint(195f, 130f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke( // x pt 2
            points = listOf(DrawingPoint(195f, 115f), DrawingPoint(180f, 130f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke( // 3
            points = listOf(DrawingPoint(202f, 110f), DrawingPoint(212f, 110f), DrawingPoint(207f, 115f), DrawingPoint(212f, 120f), DrawingPoint(202f, 120f)),
            color = Color.White,
            width = 4f
        ))

        // Arrow to next step
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(380f, 100f), DrawingPoint(420f, 100f), DrawingPoint(412f, 92f), DrawingPoint(420f, 100f), DrawingPoint(412f, 108f)),
            color = Color(0xFF64B5F6),
            width = 6f
        ))

        // Student's error equation: "sin x = x + x^3/6  (Sign Error marked in red!)"
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(40f, 180f), DrawingPoint(80f, 180f)), // s-i-n
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(90f, 180f), DrawingPoint(105f, 180f)), // =
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(90f, 185f), DrawingPoint(105f, 185f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(115f, 175f), DrawingPoint(125f, 190f)), // x
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(125f, 175f), DrawingPoint(115f, 190f)),
            color = Color.White
        ))

        // The critical sign mistake: '+' instead of '-'
        // Let's make it a bright warning color
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(140f, 182f), DrawingPoint(155f, 182f)), // + part 1
            color = Color(0xFFFF5252),
            width = 8f
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(147f, 175f), DrawingPoint(147f, 190f)), // + part 2
            color = Color(0xFFFF5252),
            width = 8f
        ))

        // "x^3 / 6"
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(170f, 185f), DrawingPoint(210f, 185f)), // div bar
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(180f, 165f), DrawingPoint(190f, 180f)), // num x
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(190f, 165f), DrawingPoint(180f, 180f)),
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(195f, 170f), DrawingPoint(199f, 166f)), // exp 3
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(185f, 192f), DrawingPoint(185f, 205f), DrawingPoint(193f, 205f)), // den 6
            color = Color.White
        ))

        // Final incorrect step: "lim = (x + x^3/6 - x)/x^3 = 1/6"
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(40f, 250f), DrawingPoint(60f, 250f), // =
                DrawingPoint(80f, 250f), DrawingPoint(120f, 250f)
            ),
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(135f, 245f), DrawingPoint(150f, 258f)), // = 1/6
            color = Color(0xFFFF8A80),
            width = 6f
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(155f, 245f), DrawingPoint(170f, 258f)),
            color = Color(0xFFFF8A80),
            width = 6f
        ))

        return strokes
    }

    private fun createPhysicsStrokes(): List<DrawingStroke> {
        val strokes = mutableListOf<DrawingStroke>()
        
        // Incline plane drawing (Triangle)
        // Hypotenuse
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(50f, 250f), DrawingPoint(300f, 120f)),
            color = Color(0xFF81C784),
            width = 6f
        ))
        // Base
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(50f, 250f), DrawingPoint(300f, 250f)),
            color = Color(0xFF81C784),
            width = 4f
        ))
        // Height
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(300f, 120f), DrawingPoint(300f, 250f)),
            color = Color(0xFF81C784),
            width = 4f
        ))
        // Angle 30°
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(75f, 245f), DrawingPoint(80f, 250f)),
            color = Color(0xFF34D399),
            width = 4f
        ))

        // Block on hypotenuse at (180, 182)
        // Block box (using simple connected lines)
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(150f, 185f),
                DrawingPoint(180f, 165f),
                DrawingPoint(200f, 195f),
                DrawingPoint(170f, 215f),
                DrawingPoint(150f, 185f)
            ),
            color = Color(0xFFFFA726),
            width = 5f
        ))

        // Gravity downward vector (Fg)
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(175f, 190f), DrawingPoint(175f, 245f)),
            color = Color(0xFFFF5252),
            width = 5f
        ))
        // Gravity arrow tip
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(170f, 238f), DrawingPoint(175f, 245f), DrawingPoint(180f, 238f)),
            color = Color(0xFFFF5252),
            width = 5f
        ))

        // Normal Force vector perpendicular to incline
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(175f, 190f), DrawingPoint(145f, 150f)),
            color = Color(0xFF64B5F6)
        ))

        // Incorrect Project Equation down incline:
        // "F_parallel = m * g * cos(30°)" (Highlighted incorrect "cos" projection in red/orange)
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(330f, 80f), DrawingPoint(450f, 80f)), // Equation title
            color = Color.White,
            width = 4f
        ))
        
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(330f, 120f), DrawingPoint(375f, 120f), // F_p = 
                DrawingPoint(380f, 115f), DrawingPoint(395f, 130f)  // m
            ),
            color = Color.White
        ))

        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(400f, 128f), DrawingPoint(410f, 120f), // g
                DrawingPoint(415f, 128f), DrawingPoint(420f, 120f)
            ),
            color = Color.White
        ))

        // The cosine projection error: "cos(30)" instead of "sin(30)"
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(430f, 120f), DrawingPoint(460f, 120f), // cos
                DrawingPoint(468f, 115f), DrawingPoint(485f, 115f)  // (30°)
            ),
            color = Color(0xFFFFA726), // warning projection highlight
            width = 7f
        ))

        // Calculation: "a = 9.8 * 0.866 = 8.49 m/s^2"
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(330f, 170f), DrawingPoint(350f, 170f), // a =
                DrawingPoint(360f, 170f), DrawingPoint(390f, 170f) // 9.8
            ),
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(400f, 170f), DrawingPoint(430f, 170f), // * 0.866
                DrawingPoint(440f, 170f), DrawingPoint(480f, 170f) // = 8.49
            ),
            color = Color(0xFFFF7043)
        ))

        return strokes
    }

    private fun createChemistryStrokes(): List<DrawingStroke> {
        val strokes = mutableListOf<DrawingStroke>()
        
        // Let's write "2 Fe + 3 O_2 -> 2 Fe_2 O_3" (Unbalanced Reactants stoichiometry!)
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(40f, 80f), DrawingPoint(55f, 65f), // 2
                DrawingPoint(70f, 60f), DrawingPoint(75f, 85f)  // Fe
            ),
            color = Color.White
        ))

        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(120f, 75f), DrawingPoint(140f, 75f)), // +
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(130f, 65f), DrawingPoint(130f, 85f)),
            color = Color.White
        ))

        // Coefficient '3' and 'O₂'
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(165f, 60f), DrawingPoint(175f, 60f), // 3
                DrawingPoint(190f, 60f), DrawingPoint(195f, 80f)  // O
            ),
            color = Color.White
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(205f, 82f), DrawingPoint(212f, 82f)), // sub 2
            color = Color.White
        ))

        // Reaction Arrow ->
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(235f, 75f), DrawingPoint(285f, 75f), DrawingPoint(278f, 67f), DrawingPoint(285f, 75f), DrawingPoint(278f, 83f)),
            color = Color(0xFF64B5F6),
            width = 6f
        ))

        // Product "2 Fe2O3"
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(310f, 60f), DrawingPoint(320f, 60f), // 2
                DrawingPoint(335f, 60f), DrawingPoint(340f, 80f)  // Fe
            ),
            color = Color(0xFFFF5252), // Chemistry Product
            width = 5f
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(350f, 82f), DrawingPoint(356f, 82f)), // sub 2
            color = Color(0xFFFF5252),
            width = 4f
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(365f, 60f), DrawingPoint(375f, 80f)), // O
            color = Color(0xFFFF5252),
            width = 5f
        ))
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(385f, 82f), DrawingPoint(392f, 82f)), // sub 3
            color = Color(0xFFFF5252),
            width = 4f
        ))

        // Mistake Highlight bubble around O reactants: 3 * O2 = 6 atoms -> 2 * Fe2O3 has 2 * 3 = 6 atoms.
        // But Iron: 2 Fe on LHS vs 4 Fe on RHS. It's totally unbalanced!
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(30f, 50f),
                DrawingPoint(100f, 50f),
                DrawingPoint(100f, 100f),
                DrawingPoint(30f, 100f),
                DrawingPoint(30f, 50f)
            ),
            color = Color(0xFFFFBC00), // Balanced warning circle
            width = 3f
        ))

        // Ratio Equation step: "moles O2 = 4.0 moles Fe * (3 / 2) = 6.0 moles"
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(40f, 160f), DrawingPoint(90f, 160f),  // mol O2 =
                DrawingPoint(105f, 160f), DrawingPoint(145f, 160f) // 4.0
            ),
            color = Color.White
        ))
        
        strokes.add(DrawingStroke(
            points = listOf(DrawingPoint(155f, 160f), DrawingPoint(170f, 160f)), // *
            color = Color.White
        ))

        // Bracketed incorrect ratio "(3/2)"
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(180f, 140f), DrawingPoint(180f, 180f), // (
                DrawingPoint(185f, 160f), DrawingPoint(205f, 160f)  // division block
            ),
            color = Color(0xFFFF5252),
            width = 6f
        ))
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(210f, 140f), DrawingPoint(210f, 180f) // )
            ),
            color = Color(0xFFFF5252),
            width = 6f
        ))

        // Result: "= 6.0 moles"
        strokes.add(DrawingStroke(
            points = listOf(
                DrawingPoint(225f, 160f), DrawingPoint(245f, 160f), // =
                DrawingPoint(255f, 160f), DrawingPoint(295f, 160f) // 6.0 mol
            ),
            color = Color.White
        ))

        return strokes
    }
}
