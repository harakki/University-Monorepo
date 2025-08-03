plugins {
    java
    application
}

repositories {
    mavenCentral()
}

val junitBomVersion by extra("5.12.0")

dependencies {
    testImplementation(platform("org.junit:junit-bom:$junitBomVersion"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

application {
    mainClass.set("com.harakki.uni.server.software.cw01.Main")
}

tasks.jar {
    manifest {
        attributes("Main-Class" to application.mainClass.get())
    }
}

tasks.test {
    useJUnitPlatform()
}
