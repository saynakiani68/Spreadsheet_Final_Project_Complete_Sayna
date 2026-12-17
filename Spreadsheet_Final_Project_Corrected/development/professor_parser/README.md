# Stage 5: real professor Parser adapter (historical verification)

The professor's `expression-factory.jar` is **not bundled** because the permissions for redistribution were not established. The final application does not need it.

`ProfessorParserStage5Demo.java` is an isolated example showing `ExpressionBuilder`, `AbstractFactory`, and `AbstractNode` working together with our own Composite evaluation nodes.

Compile inside project root after compiling the production classes:

```bash
javac -cp target/classes:/path/to/expression-factory.jar -d /tmp development/professor_parser/ProfessorParserStage5Demo.java
java -cp target/classes:/path/to/expression-factory.jar:/tmp ProfessorParserStage5Demo
```

On Windows use `;` instead of `:` in classpath values.

Observed local output:

```text
1+2 = 3.0
3*5+4 = 19.0
1+2*4 = 9.0
```

Stage 10 intentionally replaces this external parser with a self-contained Shunting Yard implementation.
