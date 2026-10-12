import groovy.json.JsonSlurper

val modManifest = JsonSlurper().parse(file("src/main/resources/manifest.json")) as Map<*, *>

version = modManifest["Version"] as String
group = "gg.alexandre"

tasks.jar {
    var serverVersion = modManifest["ServerVersion"] as String;
    if (serverVersion.contains("=")) {
        serverVersion = serverVersion.split("=")[1].trim().substringBefore(" ")
    }

    archiveFileName.set("${modManifest["Name"]}-${modManifest["Version"]}-Hytale-${serverVersion}.jar")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-core:5.21.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    systemProperty("java.util.logging.manager", "com.hypixel.hytale.logger.backend.HytaleLogManager")
    jvmArgs("-XX:+EnableDynamicAgentLoading")
}
