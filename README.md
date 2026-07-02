# Chaps Challenge

## SWEN225 Team 6

### Instructions:

Maven was used for this project.

#### IntelliJ:

Open `pom.xml` with IntelliJ.  
Run `Main.java` in `src/main/java/nz/ac/wgtn/swen225/lc/app` to start the game.

#### Eclipse:
Import the project as an existing Maven project.  
Run `Main.java` in `src/main/java/nz/ac/wgtn/swen225/lc/app` to start the game.

---

Tests are stored in `src/test/java/nz/ac/wgtn/swen225/lc/..`.

Evidence of test coverage can be found in `docs/coverage/../moduleCoverage.png` and `docs/coverage/../index.html`..

JavaDocs and UML diagrams can be found in `docs/apidocs/index.html`.

#### Note:

The Package dependency graph on the JavaDoc home page is not correct.  
Here is the correct one:

```mermaid
graph RL
    nz.ac.wgtn.swen225.lc.App --> nz.ac.wgtn.swen225.lc.Domain
    nz.ac.wgtn.swen225.lc.Fuzz --> nz.ac.wgtn.swen225.lc.App
    nz.ac.wgtn.swen225.lc.Recorder --> nz.ac.wgtn.swen225.lc.App
    nz.ac.wgtn.swen225.lc.App --> nz.ac.wgtn.swen225.lc.Recorder
    nz.ac.wgtn.swen225.lc.Recorder --> nz.ac.wgtn.swen225.lc.Persistency
    nz.ac.wgtn.swen225.lc.App --> nz.ac.wgtn.swen225.lc.Renderer
    nz.ac.wgtn.swen225.lc.Persistency --> nz.ac.wgtn.swen225.lc.Domain
    nz.ac.wgtn.swen225.lc.App --> nz.ac.wgtn.swen225.lc.Persistency
    nz.ac.wgtn.swen225.lc.Renderer --> nz.ac.wgtn.swen225.lc.Domain
```

---

In-game help can be found by clicking `Help > Game Rules` in the top navigation bar. 

### 3rd Party Dependencies:

See `pom.xml` for more details.

- [JUnit5 v5.8.1](https://mvnrepository.com/artifact/org.junit.jupiter)
- [GSON v2.13.1](https://mvnrepository.com/artifact/com.google.code.gson/gson)

### Tools Used:

- [Apache Maven Javadoc Plugin](https://maven.apache.org/plugins/maven-javadoc-plugin/index.html)
- [PlantUML](https://plantuml.com/)
- [UML Doclet](https://mvnrepository.com/artifact/nl.talsmasoftware/umldoclet)