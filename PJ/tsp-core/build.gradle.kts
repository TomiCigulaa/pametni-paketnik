plugins { `java-library` }
java { sourceCompatibility = JavaVersion.VERSION_11; targetCompatibility = JavaVersion.VERSION_11 }
tasks.register<JavaExec>("coreChecks") {
    dependsOn("testClasses")
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("CoreChecks")
}
tasks.named("check") { dependsOn("coreChecks") }
