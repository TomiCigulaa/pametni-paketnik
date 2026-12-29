plugins { application }
dependencies { implementation(project(":tsp-core")) }
application { mainClass.set("TSPTest") }

tasks.register<JavaExec>("live") {
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("LiveTour")
    args(project.findProperty("instance")?.toString() ?: "eil101.tsp")
}
tasks.register<JavaExec>("experiments") {
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("Experiments")
    args(rootProject.file("../UEA").absolutePath)
}
tasks.named("check") { dependsOn("run") }
