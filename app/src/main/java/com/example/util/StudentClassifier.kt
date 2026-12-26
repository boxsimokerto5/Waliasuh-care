package com.example.util

import com.example.data.model.ChildStudent

object StudentClassifier {

    fun isFemaleGenderText(rawGender: String): Boolean {
        val g = rawGender.trim().lowercase()
        if (g.isBlank()) return false
        return g == "p" ||
            g == "pr" ||
            g == "w" ||
            g == "f" ||
            g.contains("perempuan") ||
            g.contains("putri") ||
            g.contains("wanita") ||
            g.contains("female") ||
            g.contains("cewek") ||
            g.contains("siswi") ||
            g.contains("santriwati")
    }

    fun isMaleGenderText(rawGender: String): Boolean {
        val g = rawGender.trim().lowercase()
        if (g.isBlank()) return false
        return g == "l" ||
            g == "lk" ||
            g == "m" ||
            g.contains("laki") ||
            g.contains("putra") ||
            g.contains("pria") ||
            g.contains("male") ||
            g.contains("cowok") ||
            g.contains("santriwan")
    }

    fun detectGenderCode(
        rawGender: String,
        rawRoom: String = "",
        rawDorm: String = ""
    ): String {
        if (isFemaleGenderText(rawGender)) return "P"
        if (isMaleGenderText(rawGender)) return "L"

        val r = rawRoom.trim().lowercase()
        val d = rawDorm.trim().lowercase()
        if (
            r.startsWith("pp") ||
            r.startsWith("ap") ||
            r.startsWith("pi") ||
            r.contains("putri") ||
            d.contains("putri") ||
            d.contains("perempuan") ||
            d.contains("banat") ||
            d.contains("nisa")
        ) {
            return "P"
        }
        return "L"
    }

    fun hasExplicitGenderSignal(
        rawGender: String,
        rawRoom: String = "",
        rawDorm: String = ""
    ): Boolean {
        if (isFemaleGenderText(rawGender) || isMaleGenderText(rawGender)) return true
        val r = rawRoom.trim().lowercase()
        val d = rawDorm.trim().lowercase()
        return r.startsWith("pp") ||
            r.startsWith("ap") ||
            r.startsWith("pi") ||
            r.startsWith("pl") ||
            r.startsWith("al") ||
            r.contains("putri") ||
            r.contains("putra") ||
            d.contains("putri") ||
            d.contains("putra") ||
            d.contains("perempuan") ||
            d.contains("laki") ||
            d.contains("banat") ||
            d.contains("banin") ||
            d.contains("nisa")
    }

    fun isFemaleStudent(student: ChildStudent): Boolean {
        val d = student.dormitory.trim().lowercase()
        val r = student.roomNumber.trim().lowercase()
        return isFemaleGenderText(student.gender) ||
            d.contains("putri") ||
            d.contains("perempuan") ||
            d.contains("banat") ||
            d.contains("nisa") ||
            r.startsWith("pp") ||
            r.startsWith("ap") ||
            r.startsWith("pi") ||
            r.contains("putri")
    }

    fun isMaleStudent(student: ChildStudent): Boolean = !isFemaleStudent(student)

    /**
     * Pre-built O(1) lookup index for fast barcode/QR card scanning across hundreds of students.
     */
    class StudentLookupIndex internal constructor(
        private val students: List<ChildStudent>,
        private val byCleanNik: Map<String, ChildStudent>,
        private val byNisLower: Map<String, ChildStudent>,
        private val byId: Map<String, ChildStudent>
    ) {
        fun findExact(rawCode: String): ChildStudent? {
            val q = rawCode.trim()
            if (q.isEmpty()) return null

            byId[q]?.let { return it }

            val qDigits = StudentCsvParser.cleanDigitsOnly(q)
            if (qDigits.length >= 6) {
                byCleanNik[qDigits]?.let { return it }
            }
            if (qDigits.isNotEmpty() && qDigits == q) {
                byCleanNik[qDigits]?.let { return it }
            }

            return byNisLower[q.lowercase()]
        }

        fun find(rawCode: String): ChildStudent? {
            val q = rawCode.trim()
            if (q.isEmpty()) return null

            findExact(q)?.let { return it }

            // Fallback partial name match only if no exact ID/NIK/NIS hit
            return students.firstOrNull {
                it.name.trim().contains(q, ignoreCase = true)
            }
        }
    }

    fun buildIndex(students: List<ChildStudent>): StudentLookupIndex {
        val byCleanNik = HashMap<String, ChildStudent>(students.size)
        val byNisLower = HashMap<String, ChildStudent>(students.size)
        val byId = HashMap<String, ChildStudent>(students.size)
        students.forEach { st ->
            if (st.id > 0L) {
                byId.putIfAbsent(st.id.toString(), st)
            }
            val cleanNik = StudentCsvParser.cleanDigitsOnly(st.nik)
            if (cleanNik.isNotBlank()) {
                byCleanNik.putIfAbsent(cleanNik, st)
            }
            val cleanNis = st.nis.trim().lowercase()
            if (cleanNis.isNotBlank()) {
                byNisLower.putIfAbsent(cleanNis, st)
            }
        }
        return StudentLookupIndex(
            students = students,
            byCleanNik = byCleanNik,
            byNisLower = byNisLower,
            byId = byId
        )
    }

    fun findMatchingFemaleStudent(
        femaleStudents: List<ChildStudent>,
        rawCode: String
    ): ChildStudent? = findMatchingStudent(femaleStudents, rawCode)

    fun findMatchingStudent(
        students: List<ChildStudent>,
        rawCode: String
    ): ChildStudent? {
        val q = rawCode.trim()
        if (q.isEmpty()) return null
        val qDigits = StudentCsvParser.cleanDigitsOnly(q)

        // Prioritaskan kecocokan eksak NIK / NIS / ID sebelum pencarian nama parsial
        return students.firstOrNull {
            val cleanNik = StudentCsvParser.cleanDigitsOnly(it.nik)
            (cleanNik.isNotBlank() && (cleanNik.equals(q, ignoreCase = true) || (qDigits.length >= 6 && cleanNik == qDigits))) ||
                (it.nis.isNotBlank() && it.nis.trim().equals(q, ignoreCase = true)) ||
                it.id.toString() == q
        } ?: students.firstOrNull {
            it.name.trim().contains(q, ignoreCase = true)
        }
    }
}
