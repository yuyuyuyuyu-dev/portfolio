package dev.yuyuyuyuyu.website.data

enum class TechKind { Language, FrameworkOrTool }

enum class Tech(
    val label: String,
    val kind: TechKind,
) {
    Bash(label = "Bash", kind = TechKind.Language),
    Kotlin(label = "Kotlin", kind = TechKind.Language),
    Rust(label = "Rust", kind = TechKind.Language),
    Swift(label = "Swift", kind = TechKind.Language),
    TypeScript(label = "TypeScript", kind = TechKind.Language),
    ComposeMultiplatform(label = "Compose Multiplatform", kind = TechKind.FrameworkOrTool),
    Docker(label = "Docker", kind = TechKind.FrameworkOrTool),
    GitHubActions(label = "GitHub Actions", kind = TechKind.FrameworkOrTool),
    Gradle(label = "Gradle", kind = TechKind.FrameworkOrTool),
    JetpackCompose(label = "Jetpack Compose", kind = TechKind.FrameworkOrTool),
    NodeJs(label = "Node.js", kind = TechKind.FrameworkOrTool),
    React(label = "React", kind = TechKind.FrameworkOrTool),
    SwiftUI(label = "SwiftUI", kind = TechKind.FrameworkOrTool),
    Tauri(label = "Tauri", kind = TechKind.FrameworkOrTool),
}
