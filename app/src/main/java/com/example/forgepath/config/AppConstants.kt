package com.example.forgepath.config

/**
 * JEEPath App Constants
 * Central configuration for subjects, chapters, and static data.
 * Firebase-ready: These constants define the structure that maps to Firestore collections.
 */
object AppConstants {

    const val APP_NAME = "JEEPath"
    const val APP_TAGLINE = "Your Smart JEE Practice Companion"

    // ── SubjectModel IDs ─────────────────────────────────────────────────────
    const val SUBJECT_PHYSICS = "physics"
    const val SUBJECT_CHEMISTRY = "chemistry"
    const val SUBJECT_MATHEMATICS = "mathematics"

    // ── Exam Modes ──────────────────────────────────────────────────────
    const val EXAM_JEE_MAIN = "jee_main"
    const val EXAM_JEE_ADVANCED = "jee_advanced"

    // ── Class Levels ────────────────────────────────────────────────────
    const val CLASS_11 = "class_11"
    const val CLASS_12 = "class_12"

    // ── Test Configuration Defaults ─────────────────────────────────────
    const val DEFAULT_QUESTION_COUNT = 10
    const val DEFAULT_TIME_PER_QUESTION_SECONDS = 45
    const val DAILY_CHALLENGE_QUESTION_COUNT = 10
    const val MAX_QUESTION_COUNT = 50
    const val MIN_QUESTION_COUNT = 5

    // ── Question Count Presets ──────────────────────────────────────────
    val QUESTION_COUNT_PRESETS = listOf(5, 10, 20, 30)

    // ── Time Limit Presets (in minutes) ─────────────────────────────────
    val TIME_LIMIT_PRESETS = listOf(5, 10, 15, 30, 45, 60)

    // ── Mock Test Duration Presets (in minutes) ─────────────────────────
    val MOCK_TEST_DURATIONS = listOf(15, 30, 45, 60, 90, 120, 180)

    // ── JEE Marking Scheme ──────────────────────────────────────────────
    const val JEE_MCQ_POSITIVE_MARKS = 4
    const val JEE_MCQ_NEGATIVE_MARKS = 1.0
    const val JEE_NUMERICAL_POSITIVE_MARKS = 4
    const val JEE_NUMERICAL_NEGATIVE_MARKS = 0.0
    const val JEE_NEGATIVE_MARKING_FRACTION = 0.25  // -1/4 for wrong answer

    // ── Streak Configuration ────────────────────────────────────────────
    const val STREAK_RESET_HOUR = 0 // Midnight
    const val MAX_DAILY_GOAL_QUESTIONS = 100
    const val DEFAULT_DAILY_GOAL = 20

    // ── Firebase Collection Names (stubs for integration) ───────────────
    object Collections {
        const val USERS = "users"
        const val SUBJECTS = "subjects"
        const val CHAPTERS = "chapters"
        const val QUESTIONS = "questions"
        const val TESTS = "tests"
        const val RESULTS = "results"
        const val DAILY_CHALLENGES = "daily_challenges"
        const val MOCK_TESTS = "mock_tests"
        const val FORMULAS = "formulas"
        const val CONCEPTS = "concepts"
        const val BOOKMARKS = "bookmarks"
        const val PROGRESS = "progress"
        const val STUDY_SESSIONS = "study_sessions"
    }

    // ── Gemini Configuration ────────────────────────────────────────────
    object AI {
        const val MODEL_NAME = "gemini-2.0-flash"
        const val BASE_URL = "https://generativelanguage.googleapis.com/"
        const val MAX_OUTPUT_TOKENS = 8192
        const val TEMPERATURE = 0.15
        const val TOP_P = 0.95
        const val TOP_K = 40
    }

    // ── Physics Chapters (Class 11 + Class 12) ──────────────────────────
    val PHYSICS_CHAPTERS = listOf(
        // Class 11
        ChapterDef("phy_units", "Units and Measurements", "class_11", 1),
        ChapterDef("phy_motion_straight", "Motion in a Straight Line", "class_11", 1),
        ChapterDef("phy_motion_plane", "Motion in a Plane", "class_11", 2),
        ChapterDef("phy_laws_motion", "Laws of Motion", "class_11", 2),
        ChapterDef("phy_work_energy", "Work, Energy and Power", "class_11", 2),
        ChapterDef("phy_rotational", "System of Particles and Rotational Motion", "class_11", 3),
        ChapterDef("phy_gravitation", "Gravitation", "class_11", 2),
        ChapterDef("phy_mechanical_prop_solids", "Mechanical Properties of Solids", "class_11", 1),
        ChapterDef("phy_mechanical_prop_fluids", "Mechanical Properties of Fluids", "class_11", 2),
        ChapterDef("phy_thermal_prop", "Thermal Properties of Matter", "class_11", 1),
        ChapterDef("phy_thermodynamics", "Thermodynamics", "class_11", 2),
        ChapterDef("phy_kinetic_theory", "Kinetic Theory", "class_11", 2),
        ChapterDef("phy_oscillations", "Oscillations", "class_11", 2),
        ChapterDef("phy_waves", "Waves", "class_11", 2),
        // Class 12
        ChapterDef("phy_electric_charges", "Electric Charges and Fields", "class_12", 2),
        ChapterDef("phy_electrostatic_potential", "Electrostatic Potential and Capacitance", "class_12", 3),
        ChapterDef("phy_current_electricity", "Current Electricity", "class_12", 2),
        ChapterDef("phy_moving_charges", "Moving Charges and Magnetism", "class_12", 3),
        ChapterDef("phy_magnetism", "Magnetism and Matter", "class_12", 2),
        ChapterDef("phy_emf_induction", "Electromagnetic Induction", "class_12", 3),
        ChapterDef("phy_alternating_current", "Alternating Current", "class_12", 2),
        ChapterDef("phy_em_waves", "Electromagnetic Waves", "class_12", 1),
        ChapterDef("phy_ray_optics", "Ray Optics and Optical Instruments", "class_12", 2),
        ChapterDef("phy_wave_optics", "Wave Optics", "class_12", 3),
        ChapterDef("phy_dual_nature", "Dual Nature of Radiation and Matter", "class_12", 2),
        ChapterDef("phy_atoms", "Atoms", "class_12", 2),
        ChapterDef("phy_nuclei", "Nuclei", "class_12", 2),
        ChapterDef("phy_semiconductor", "Semiconductor Electronics", "class_12", 2)
    )

    // ── Chemistry Chapters ──────────────────────────────────────────────
    val CHEMISTRY_CHAPTERS = listOf(
        // Class 11
        ChapterDef("chem_basic_concepts", "Some Basic Concepts of Chemistry", "class_11", 1),
        ChapterDef("chem_atomic_structure", "Structure of Atom", "class_11", 2),
        ChapterDef("chem_classification", "Classification of Elements", "class_11", 1),
        ChapterDef("chem_chemical_bonding", "Chemical Bonding and Molecular Structure", "class_11", 3),
        ChapterDef("chem_states_matter", "States of Matter", "class_11", 1),
        ChapterDef("chem_thermodynamics", "Thermodynamics", "class_11", 2),
        ChapterDef("chem_equilibrium", "Equilibrium", "class_11", 3),
        ChapterDef("chem_redox", "Redox Reactions", "class_11", 2),
        ChapterDef("chem_hydrogen", "Hydrogen", "class_11", 1),
        ChapterDef("chem_s_block", "The s-Block Elements", "class_11", 1),
        ChapterDef("chem_p_block_1", "The p-Block Elements (Group 13-14)", "class_11", 2),
        ChapterDef("chem_organic_basics", "Organic Chemistry - Basic Principles", "class_11", 3),
        ChapterDef("chem_hydrocarbons", "Hydrocarbons", "class_11", 2),
        ChapterDef("chem_environmental", "Environmental Chemistry", "class_11", 1),
        // Class 12
        ChapterDef("chem_solutions", "Solutions", "class_12", 2),
        ChapterDef("chem_electrochemistry", "Electrochemistry", "class_12", 3),
        ChapterDef("chem_chemical_kinetics", "Chemical Kinetics", "class_12", 2),
        ChapterDef("chem_surface_chemistry", "Surface Chemistry", "class_12", 1),
        ChapterDef("chem_isolation", "General Principles of Isolation", "class_12", 1),
        ChapterDef("chem_p_block_2", "The p-Block Elements (Group 15-18)", "class_12", 2),
        ChapterDef("chem_d_f_block", "The d- and f-Block Elements", "class_12", 2),
        ChapterDef("chem_coordination", "Coordination Compounds", "class_12", 3),
        ChapterDef("chem_haloalkanes", "Haloalkanes and Haloarenes", "class_12", 2),
        ChapterDef("chem_alcohols", "Alcohols, Phenols and Ethers", "class_12", 2),
        ChapterDef("chem_aldehydes", "Aldehydes, Ketones and Carboxylic Acids", "class_12", 3),
        ChapterDef("chem_amines", "Amines", "class_12", 2),
        ChapterDef("chem_biomolecules", "Biomolecules", "class_12", 1),
        ChapterDef("chem_polymers", "Polymers", "class_12", 1),
        ChapterDef("chem_chemistry_everyday", "Chemistry in Everyday Life", "class_12", 1)
    )

    // ── Mathematics Chapters ────────────────────────────────────────────
    val MATHEMATICS_CHAPTERS = listOf(
        // Class 11
        ChapterDef("math_sets", "Sets", "class_11", 1),
        ChapterDef("math_relations_functions", "Relations and Functions", "class_11", 2),
        ChapterDef("math_trigonometric", "Trigonometric Functions", "class_11", 2),
        ChapterDef("math_complex_numbers", "Complex Numbers and Quadratic Equations", "class_11", 2),
        ChapterDef("math_linear_inequalities", "Linear Inequalities", "class_11", 1),
        ChapterDef("math_permutations", "Permutations and Combinations", "class_11", 2),
        ChapterDef("math_binomial", "Binomial Theorem", "class_11", 2),
        ChapterDef("math_sequences", "Sequences and Series", "class_11", 2),
        ChapterDef("math_straight_lines", "Straight Lines", "class_11", 2),
        ChapterDef("math_conic_sections", "Conic Sections", "class_11", 3),
        ChapterDef("math_3d_geometry_intro", "Introduction to Three Dimensional Geometry", "class_11", 1),
        ChapterDef("math_limits", "Limits and Derivatives", "class_11", 3),
        ChapterDef("math_statistics", "Statistics", "class_11", 1),
        ChapterDef("math_probability_1", "Probability", "class_11", 2),
        // Class 12
        ChapterDef("math_relations_functions_2", "Relations and Functions (Advanced)", "class_12", 2),
        ChapterDef("math_inverse_trig", "Inverse Trigonometric Functions", "class_12", 2),
        ChapterDef("math_matrices", "Matrices", "class_12", 2),
        ChapterDef("math_determinants", "Determinants", "class_12", 3),
        ChapterDef("math_continuity", "Continuity and Differentiability", "class_12", 3),
        ChapterDef("math_derivatives_app", "Application of Derivatives", "class_12", 3),
        ChapterDef("math_integrals", "Integrals", "class_12", 3),
        ChapterDef("math_integrals_app", "Application of Integrals", "class_12", 2),
        ChapterDef("math_diff_equations", "Differential Equations", "class_12", 3),
        ChapterDef("math_vector_algebra", "Vector Algebra", "class_12", 2),
        ChapterDef("math_3d_geometry", "Three Dimensional Geometry", "class_12", 3),
        ChapterDef("math_linear_programming", "Linear Programming", "class_12", 1),
        ChapterDef("math_probability_2", "Probability (Advanced)", "class_12", 2)
    )

    /**
     * Chapter definition used for static configuration.
     * @param id Unique chapter identifier (Firebase doc ID)
     * @param name Display name
     * @param classLevel Either "class_11" or "class_12"
     * @param difficultyLevel 1=Easy, 2=Medium, 3=Hard
     */
    data class ChapterDef(
        val id: String,
        val name: String,
        val classLevel: String,
        val difficultyLevel: Int
    )
}
