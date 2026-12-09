package com.shary.app.architecture

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the UI-variant boundary with a source scan instead of a build-plugin
 * dependency.
 *
 * Variant code may depend on pure contracts, the design system, Compose, and UI
 * utilities. It must never reach into ViewModels, infrastructure, domain
 * models, Hilt, or Compose/Android for neutral `core/` packages. These checks
 * scan source text only, mirroring [com.shary.app.security.BackupPolicyTest]'s
 * `projectFile` fallback so they run from either the repository root or the
 * `app` module directory.
 */
class UiVariantArchitectureTest {

    @Test
    fun uiVariantsDoNotImportViewModelsInfrastructureOrHilt() {
        val files = sourceFiles(projectDirectory(UI_VARIANTS_ROOT)) +
            sourceFiles(projectDirectory(LAB_VARIANTS_ROOT))
        assertNoForbiddenImports(
            rule = "ui/variants must stay free of host state and infrastructure",
            sourceRoot = projectDirectory(SOURCE_ROOT),
            files = files,
            forbiddenPackages = UI_VARIANT_FORBIDDEN
        )
    }

    @Test
    fun futureUiVariantLayoutsDoNotImportHostStateDomainOrHilt() {
        val variantDirectories = nestedUiVariantDirectories()
        assertNoForbiddenImports(
            rule = "nested ui/**/variants layouts must stay free of host state, " +
                "core.domain, and infrastructure",
            sourceRoot = projectDirectory(SOURCE_ROOT),
            files = variantDirectories.flatMap(::sourceFiles),
            forbiddenPackages = NESTED_UI_VARIANT_FORBIDDEN
        )
    }

    @Test
    fun standardSourcesDoNotImportResearchVariantScreens() {
        val files = sourceFiles(projectDirectory(SOURCE_ROOT)) +
            sourceFiles(projectDirectory(STANDARD_SOURCE_ROOT))
        val violations = files.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                val imported = importedName(line) ?: return@mapIndexedNotNull null
                if (RESEARCH_VARIANT_IMPORT.containsMatchIn(imported)) {
                    "${relativePath(file, projectDirectory(SOURCE_ROOT))}:${index + 1} imports $imported"
                } else {
                    null
                }
            }
        }
        assertTrue(
            "standard sources must not reference ledger/canvas/console screens — " +
                "${violations.size} violation(s):\n  ${violations.joinToString("\n  ")}",
            violations.isEmpty()
        )
    }

    @Test
    fun coreVariantsStayFreeOfUiAndroidAndInfrastructure() {
        val root = projectDirectory(CORE_VARIANTS_ROOT)
        assertNoForbiddenImports(
            rule = "core/variants must remain pure Kotlin (no UI, Android, Compose, " +
                "ViewModels, infrastructure, or Hilt)",
            sourceRoot = projectDirectory(SOURCE_ROOT),
            files = sourceFiles(root),
            forbiddenPackages = CORE_VARIANT_FORBIDDEN
        )
    }

    @Test
    fun designSystemStaysFreeOfFeatureScreensAndHostState() {
        val root = projectDirectory(DESIGN_SYSTEM_ROOT)
        assertNoForbiddenImports(
            rule = "core/designsystem must not depend on feature code, " +
                "core.domain, ViewModels, or infrastructure",
            sourceRoot = projectDirectory(SOURCE_ROOT),
            files = sourceFiles(root),
            forbiddenPackages = DESIGN_SYSTEM_FORBIDDEN
        )
    }

    @Test
    fun importMatcherToleratesWhitespaceAliasesAndWildcards() {
        assertEquals(
            "com.shary.app.viewmodels",
            forbiddenPackageInLine("  import com.shary.app.viewmodels.FieldsViewModel as Host  ", UI_VARIANT_FORBIDDEN)
        )
        assertEquals(
            "com.shary.app.core.domain",
            forbiddenPackageInLine("import com.shary.app.core.domain.models.*", NESTED_UI_VARIANT_FORBIDDEN)
        )
        assertEquals(
            "com.shary.app.core.domain",
            forbiddenPackageInLine("import com.shary.app.core.domain.types.enums.Tag", NESTED_UI_VARIANT_FORBIDDEN)
        )
        assertEquals(
            "com.shary.app.core.domain",
            forbiddenPackageInLine("import com.shary.app.core.domain.types.enums.Tag", DESIGN_SYSTEM_FORBIDDEN)
        )
        assertEquals(
            "com.shary.app.ui.components",
            forbiddenPackageInLine("import com.shary.app.ui.components.TagChip", DESIGN_SYSTEM_FORBIDDEN)
        )
        assertEquals(
            "dagger.hilt",
            forbiddenPackageInLine("import dagger.hilt.android.lifecycle.HiltViewModel;", UI_VARIANT_FORBIDDEN)
        )
        assertEquals(
            "android",
            forbiddenPackageInLine("import android.content.Context", CORE_VARIANT_FORBIDDEN)
        )
        assertEquals(
            "androidx.hilt",
            forbiddenPackageInLine("import androidx.hilt.navigation.compose.hiltViewModel", UI_VARIANT_FORBIDDEN)
        )
        assertEquals(
            "androidx.compose",
            forbiddenPackageInLine("import androidx.compose.runtime.Composable", CORE_VARIANT_FORBIDDEN)
        )
        // The bare `android` rule must match `android.*` but not `androidx.*`.
        assertEquals(
            "android",
            forbiddenPackageInLine("import android.os.Bundle", listOf("android"))
        )
        assertNull(forbiddenPackageInLine("import androidx.compose.runtime.Composable", listOf("android")))
        assertNull(forbiddenPackageInLine("import androidx.compose.runtime.Composable", UI_VARIANT_FORBIDDEN))
        assertNull(forbiddenPackageInLine("import kotlinx.coroutines.flow.Flow", CORE_VARIANT_FORBIDDEN))
    }

    private fun assertNoForbiddenImports(
        rule: String,
        sourceRoot: File?,
        files: List<File>,
        forbiddenPackages: List<String>
    ) {
        val violations = files.flatMap { file -> violationsIn(file, sourceRoot, forbiddenPackages) }
        assertTrue(
            buildString {
                append(rule)
                append(" — ")
                append(violations.size)
                append(" forbidden import(s):")
                violations.forEach { violation ->
                    append("\n  ")
                    append(violation.filePath)
                    append(':')
                    append(violation.line)
                    append(" imports ")
                    append(violation.importedName)
                    append(" (forbidden package '")
                    append(violation.forbiddenPackage)
                    append("')")
                }
            },
            violations.isEmpty()
        )
    }

    private fun violationsIn(
        file: File,
        sourceRoot: File?,
        forbiddenPackages: List<String>
    ): List<Violation> {
        val displayPath = relativePath(file, sourceRoot)
        return file.readLines().mapIndexedNotNull { index, line ->
            val importedName = importedName(line) ?: return@mapIndexedNotNull null
            val forbidden = forbiddenPackageIn(importedName, forbiddenPackages)
                ?: return@mapIndexedNotNull null
            Violation(
                filePath = displayPath,
                line = index + 1,
                importedName = importedName,
                forbiddenPackage = forbidden
            )
        }
    }

    /**
     * Extracts the fully qualified name from an `import` line, tolerating
     * leading/trailing whitespace, `as` aliases, wildcards, semicolons, and
     * trailing comments. Returns null for non-import lines.
     */
    private fun importedName(line: String): String? =
        IMPORT_LINE.matchEntire(line)?.groupValues?.get(1)

    private fun forbiddenPackageIn(importedName: String, forbiddenPackages: List<String>): String? {
        val normalized = importedName.removeSuffix(".*")
        return forbiddenPackages.firstOrNull { prefix ->
            normalized == prefix || normalized.startsWith("$prefix.")
        }
    }

    private fun forbiddenPackageInLine(line: String, forbiddenPackages: List<String>): String? =
        importedName(line)?.let { forbiddenPackageIn(it, forbiddenPackages) }

    private fun relativePath(file: File, sourceRoot: File?): String {
        val relative = if (sourceRoot == null) {
            null
        } else {
            runCatching { file.relativeTo(sourceRoot) }.getOrNull()
        }
        return (relative ?: file).path.replace('\\', '/')
    }

    private fun sourceFiles(root: File?): List<File> {
        if (root == null || !root.isDirectory) return emptyList()
        return root.walkTopDown()
            .filter { it.isFile }
            .filter { it.extension in SOURCE_EXTENSIONS }
            .filterNot(::isExcluded)
            .toList()
    }

    /** Covers `ui/<feature>/variants/...` layouts in main and lab; top-level `ui/variants` has its own rule. */
    private fun nestedUiVariantDirectories(): List<File> =
        listOfNotNull(
            projectDirectory(UI_ROOT),
            projectDirectory(LAB_UI_ROOT)
        ).flatMap { uiRoot ->
            val topLevelVariants = File(uiRoot, "variants")
            uiRoot.walkTopDown()
                .filter { it.isDirectory && it.name == "variants" && it != topLevelVariants }
                .toList()
        }

    private fun isExcluded(file: File): Boolean {
        if (file.name == ARCHITECTURE_TEST_FILE_NAME) return true
        val normalized = file.path.replace('\\', '/')
        return EXCLUDED_PATH_SEGMENTS.any { segment ->
            "/$segment/" in normalized || normalized.startsWith("$segment/")
        }
    }

    private fun projectDirectory(path: String): File? =
        listOf(File(path), File("../$path"), File("app/$path"), File("../../$path"))
            .firstOrNull { it.isDirectory }

    private data class Violation(
        val filePath: String,
        val line: Int,
        val importedName: String,
        val forbiddenPackage: String
    )

    private companion object {
        private const val APP_MAIN_JAVA = "app/src/main/java"
        private const val SOURCE_ROOT = "$APP_MAIN_JAVA/com/shary/app"
        private const val UI_ROOT = "$SOURCE_ROOT/ui"
        private const val UI_VARIANTS_ROOT = "$SOURCE_ROOT/ui/variants"
        private const val LAB_SOURCE_ROOT = "app/src/lab/java/com/shary/app"
        private const val LAB_UI_ROOT = "$LAB_SOURCE_ROOT/ui"
        private const val LAB_VARIANTS_ROOT = "$LAB_UI_ROOT/variants"
        private const val STANDARD_SOURCE_ROOT = "app/src/standard/java/com/shary/app"
        private const val CORE_VARIANTS_ROOT = "$SOURCE_ROOT/core/variants"
        private const val DESIGN_SYSTEM_ROOT = "$SOURCE_ROOT/core/designsystem"
        private const val ARCHITECTURE_TEST_FILE_NAME = "UiVariantArchitectureTest.kt"

        private val RESEARCH_VARIANT_IMPORT =
            Regex("""\.variants\.(ledger|canvas|console)(\.|$)""")

        private val SOURCE_EXTENSIONS = setOf("kt", "java")
        private val EXCLUDED_PATH_SEGMENTS = setOf("build", "generated")

        private val IMPORT_LINE = Regex(
            """^\s*import\s+([A-Za-z_][A-Za-z0-9_.]*(?:\.\*)?)""" +
                """(?:\s+as\s+[A-Za-z_][A-Za-z0-9_]*)?\s*;?\s*(?://.*)?$"""
        )

        private val UI_VARIANT_FORBIDDEN = listOf(
            "com.shary.app.viewmodels",
            "com.shary.app.infrastructure",
            "dagger.hilt",
            "androidx.hilt"
        )

        private val NESTED_UI_VARIANT_FORBIDDEN =
            UI_VARIANT_FORBIDDEN + "com.shary.app.core.domain"

        private val CORE_VARIANT_FORBIDDEN = listOf(
            "com.shary.app.ui",
            "com.shary.app.viewmodels",
            "com.shary.app.infrastructure",
            "dagger.hilt",
            "androidx.hilt",
            "androidx.compose",
            "android"
        )

        private val DESIGN_SYSTEM_FORBIDDEN = listOf(
            "com.shary.app.ui.screens",
            "com.shary.app.ui.components",
            "com.shary.app.application",
            "com.shary.app.core.domain",
            "com.shary.app.viewmodels",
            "com.shary.app.infrastructure",
            "dagger.hilt",
            "androidx.hilt"
        )
    }
}
