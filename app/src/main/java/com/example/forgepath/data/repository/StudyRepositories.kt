package com.example.forgepath.data.repository

import com.example.forgepath.data.model.*
import java.util.UUID

/**
 * Formula bank repository.
 * Firebase Integration Point: Sync with Firestore 'formulas' collection.
 */
class FormulaRepository {

    // In-memory storage for MVP
    private val formulas = mutableListOf<Formula>()
    private val favoriteIds = mutableSetOf<String>()

    init {
        initializeFormulas()
    }

    /**
     * Get formulas for a chapter.
     */
    fun getFormulasForChapter(chapterId: String): List<Formula> {
        return formulas.filter { it.chapterId == chapterId }
            .map { it.copy(isFavorite = it.id in favoriteIds) }
            .sortedBy { it.id }
    }

    /**
     * Get formulas for a subject.
     */
    fun getFormulasForSubject(subjectId: String): List<Formula> {
        return formulas.filter { it.subjectId == subjectId }
            .map { it.copy(isFavorite = it.id in favoriteIds) }
    }

    /**
     * Get favorite formulas.
     */
    fun getFavoriteFormulas(): List<Formula> {
        return formulas.filter { it.id in favoriteIds }
            .map { it.copy(isFavorite = true) }
    }

    /**
     * Toggle favorite status.
     */
    fun toggleFavorite(formulaId: String): Boolean {
        return if (favoriteIds.contains(formulaId)) {
            favoriteIds.remove(formulaId)
            false
        } else {
            favoriteIds.add(formulaId)
            true
        }
    }

    /**
     * Search formulas.
     */
    fun searchFormulas(query: String, subjectId: String? = null): List<Formula> {
        var result = formulas.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.formula.contains(query, ignoreCase = true) ||
            it.description.contains(query, ignoreCase = true)
        }
        subjectId?.let { sid ->
            result = result.filter { it.subjectId == sid }
        }
        return result.map { it.copy(isFavorite = it.id in favoriteIds) }
    }

    /**
     * Get random formulas for quiz mode.
     */
    fun getRandomFormulas(count: Int, subjectId: String? = null): List<Formula> {
        var pool = formulas.toList()
        subjectId?.let { sid ->
            pool = pool.filter { it.subjectId == sid }
        }
        return pool.shuffled().take(count)
    }

    // ── Initialize with seed data ───────────────────────────────────────

    private fun initializeFormulas() {
        formulas.addAll(listOf(
            // Physics - Motion
            Formula(
                id = "f_phy_001", chapterId = "phy_motion_straight", subjectId = "physics",
                title = "Equation of Motion (1st)",
                formula = "v = u + at",
                description = "Final velocity equals initial velocity plus acceleration times time",
                variables = mapOf("v" to "Final velocity", "u" to "Initial velocity", "a" to "Acceleration", "t" to "Time"),
                units = "m/s"
            ),
            Formula(
                id = "f_phy_002", chapterId = "phy_motion_straight", subjectId = "physics",
                title = "Equation of Motion (2nd)",
                formula = "s = ut + ½at²",
                description = "Displacement equation with uniform acceleration",
                variables = mapOf("s" to "Displacement", "u" to "Initial velocity", "a" to "Acceleration", "t" to "Time"),
                units = "m"
            ),
            Formula(
                id = "f_phy_003", chapterId = "phy_motion_straight", subjectId = "physics",
                title = "Equation of Motion (3rd)",
                formula = "v² = u² + 2as",
                description = "Velocity-displacement relation",
                variables = mapOf("v" to "Final velocity", "u" to "Initial velocity", "a" to "Acceleration", "s" to "Displacement"),
                units = "m²/s²"
            ),
            Formula(
                id = "f_phy_004", chapterId = "phy_laws_motion", subjectId = "physics",
                title = "Newton's Second Law",
                formula = "F = ma",
                description = "Force equals mass times acceleration",
                variables = mapOf("F" to "Force", "m" to "Mass", "a" to "Acceleration"),
                units = "N (Newton)"
            ),
            Formula(
                id = "f_phy_005", chapterId = "phy_work_energy", subjectId = "physics",
                title = "Kinetic Energy",
                formula = "KE = ½mv²",
                description = "Energy of a moving body",
                variables = mapOf("KE" to "Kinetic Energy", "m" to "Mass", "v" to "Velocity"),
                units = "J (Joules)"
            ),
            Formula(
                id = "f_phy_006", chapterId = "phy_work_energy", subjectId = "physics",
                title = "Potential Energy",
                formula = "PE = mgh",
                description = "Energy due to height in gravitational field",
                variables = mapOf("PE" to "Potential Energy", "m" to "Mass", "g" to "Gravity", "h" to "Height"),
                units = "J (Joules)"
            ),
            Formula(
                id = "f_phy_007", chapterId = "phy_gravitation", subjectId = "physics",
                title = "Universal Gravitation",
                formula = "F = Gm₁m₂/r²",
                description = "Gravitational force between two masses",
                variables = mapOf("F" to "Force", "G" to "Gravitational constant", "m₁,m₂" to "Masses", "r" to "Distance"),
                units = "N"
            ),
            // Chemistry
            Formula(
                id = "f_chem_001", chapterId = "chem_basic_concepts", subjectId = "chemistry",
                title = "Mole Concept",
                formula = "n = mass / molar mass",
                description = "Number of moles from mass",
                variables = mapOf("n" to "Number of moles", "mass" to "Mass in grams", "molar mass" to "Molecular weight"),
                units = "mol"
            ),
            Formula(
                id = "f_chem_002", chapterId = "chem_basic_concepts", subjectId = "chemistry",
                title = "Ideal Gas Law",
                formula = "PV = nRT",
                description = "Relates pressure, volume, temperature and amount of gas",
                variables = mapOf("P" to "Pressure", "V" to "Volume", "n" to "Moles", "R" to "Gas constant", "T" to "Temperature"),
                units = "Pa·m³ = mol·J/mol"
            ),
            // Mathematics
            Formula(
                id = "f_math_001", chapterId = "math_complex_numbers", subjectId = "mathematics",
                title = "Quadratic Formula",
                formula = "x = (-b ± √(b²-4ac)) / 2a",
                description = "Roots of quadratic equation ax² + bx + c = 0",
                variables = mapOf("a,b,c" to "Coefficients", "x" to "Roots")
            ),
            Formula(
                id = "f_math_002", chapterId = "math_trigonometric", subjectId = "mathematics",
                title = "Pythagorean Identity",
                formula = "sin²θ + cos²θ = 1",
                description = "Fundamental trigonometric identity",
                variables = mapOf("θ" to "Angle")
            ),
            Formula(
                id = "f_math_003", chapterId = "math_limits", subjectId = "mathematics",
                title = "Derivative (Power Rule)",
                formula = "d/dx [xⁿ] = nxⁿ⁻¹",
                description = "Derivative of x raised to power n",
                variables = mapOf("n" to "Power", "x" to "Variable")
            )
        ))
    }
}

/**
 * Concept revision repository.
 * Firebase Integration Point: Sync with Firestore 'concepts' collection.
 */
class ConceptRepository {

    private val concepts = mutableListOf<Concept>()

    init {
        initializeConcepts()
    }

    fun getConceptsForChapter(chapterId: String): List<Concept> {
        return concepts.filter { it.chapterId == chapterId }.sortedBy { it.id }
    }

    fun getConceptsForSubject(subjectId: String): List<Concept> {
        return concepts.filter { it.subjectId == subjectId }
    }

    fun getImportantConcepts(subjectId: String? = null): List<Concept> {
        var result = concepts.filter { it.isImportant }
        subjectId?.let { sid ->
            result = result.filter { it.subjectId == sid }
        }
        return result
    }

    fun searchConcepts(query: String): List<Concept> {
        return concepts.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.definition.contains(query, ignoreCase = true)
        }
    }

    private fun initializeConcepts() {
        concepts.addAll(listOf(
            Concept(
                id = "c_phy_001", chapterId = "phy_laws_motion", subjectId = "physics",
                title = "Newton's First Law (Law of Inertia)",
                definition = "A body continues in its state of rest or uniform motion unless acted upon by an external unbalanced force.",
                keyPoints = listOf(
                    "Inertia is the resistance to change in state of motion",
                    "Mass is a measure of inertia",
                    "Applies only in inertial reference frames"
                ),
                isImportant = true, examRelevance = "both"
            ),
            Concept(
                id = "c_phy_002", chapterId = "phy_laws_motion", subjectId = "physics",
                title = "Newton's Third Law",
                definition = "For every action, there is an equal and opposite reaction.",
                keyPoints = listOf(
                    "Action and reaction act on different bodies",
                    "They are simultaneous",
                    "They do not cancel each other"
                ),
                isImportant = true, examRelevance = "both"
            ),
            Concept(
                id = "c_chem_001", chapterId = "chem_atomic_structure", subjectId = "chemistry",
                title = "Bohr's Model of Atom",
                definition = "Electrons revolve around the nucleus in fixed circular orbits called energy levels or shells.",
                keyPoints = listOf(
                    "Electrons can only exist in specific energy levels",
                    "Energy is absorbed or emitted when electrons jump between levels",
                    "Angular momentum is quantized: L = nh/2π"
                ),
                isImportant = true, examRelevance = "both"
            ),
            Concept(
                id = "c_math_001", chapterId = "math_limits", subjectId = "mathematics",
                title = "Limit of a Function",
                definition = "The value a function approaches as the input approaches a given value.",
                keyPoints = listOf(
                    "Left-hand limit (LHL) and right-hand limit (RHL) must be equal for limit to exist",
                    "Limit may exist even if function is not defined at that point",
                    "L'Hôpital's rule for 0/0 and ∞/∞ forms"
                ),
                isImportant = true, examRelevance = "both"
            )
        ))
    }
}

/**
 * Bookmark repository.
 * Firebase Integration Point: Sync with Firestore 'bookmarks' collection.
 */
class BookmarkRepository {

    private val bookmarks = mutableListOf<Bookmark>()

    fun addBookmark(bookmark: Bookmark): Bookmark {
        // Remove existing if same reference
        bookmarks.removeAll { it.referenceId == bookmark.referenceId && it.type == bookmark.type }
        bookmarks.add(bookmark)
        return bookmark
    }

    fun removeBookmark(bookmarkId: String) {
        bookmarks.removeAll { it.id == bookmarkId }
    }

    fun removeBookmarkByRef(referenceId: String, type: BookmarkType) {
        bookmarks.removeAll { it.referenceId == referenceId && it.type == type }
    }

    fun getBookmarks(userId: String, type: BookmarkType? = null): List<Bookmark> {
        var result = bookmarks.filter { it.userId == userId }
        type?.let { t ->
            result = result.filter { it.type == t }
        }
        return result.sortedByDescending { it.createdAt }
    }

    fun isBookmarked(referenceId: String, type: BookmarkType): Boolean {
        return bookmarks.any { it.referenceId == referenceId && it.type == type }
    }

    fun getBookmarkCount(userId: String): Int = bookmarks.count { it.userId == userId }
}

/**
 * Daily Challenge repository.
 * Firebase Integration Point: Sync with Firestore 'daily_challenges' collection.
 */
class DailyChallengeRepository {

    private val challenges = mutableListOf<DailyChallenge>()

    fun getTodayChallenge(today: Long): DailyChallenge? {
        // using dailyChallenge without userId
        return challenges.find { it.date == today }
    }

    fun saveChallenge(challenge: DailyChallenge) {
        challenges.removeAll { it.date == challenge.date }
        challenges.add(challenge)
    }

    fun getChallengeHistory(limit: Int = 30): List<DailyChallenge> {
        return challenges
            .sortedByDescending { it.date }
            .take(limit)
    }

    fun getCompletedChallengesCount(userId: String): Int {
        // We lack isCompleted in DailyChallenge. Assuming all in history are completed for now.
        return challenges.count { true }
    }
}
