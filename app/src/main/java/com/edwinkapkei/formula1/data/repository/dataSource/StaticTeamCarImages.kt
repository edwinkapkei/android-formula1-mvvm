package com.edwinkapkei.formula1.data.repository.dataSource

object StaticTeamCarImages {
    fun getTeamCarImages(year: String): Map<String, String> {
        fun buildUrl(slug: String): String {
            val version = "v1740000001"
            val fallback = "d_common:f1:$year:fallback:car:${year}fallbackcarleft.webp"
            // Filename often strips hyphens in F1's WebP asset pipeline (e.g., redbullracing)
            val fileNameSlug = slug.replace("-", "")
            return "https://media.formula1.com/image/upload/c_lfill,h_224/q_auto/$fallback/$version/common/f1/$year/$slug/$year${fileNameSlug}carleft.webp"
        }

        return mapOf(
            "red_bull" to buildUrl("redbullracing"),
            "ferrari" to buildUrl("ferrari"),
            "mercedes" to buildUrl("mercedes"),
            "mclaren" to buildUrl("mclaren"),
            "aston_martin" to buildUrl("astonmartin"),
            "alpine" to buildUrl("alpine"),
            "williams" to buildUrl("williams"),
            "rb" to buildUrl("racingbulls"),
            "audi" to buildUrl("audi"),
            "haas" to buildUrl("haasf1team"),
            "cadillac" to buildUrl("cadillac"),
        )
    }
}
