# Agent instructions: laiki-operator

## Architecture

- **Monorepo** with 4 Maven modules:
  - `laiki-operator-api`: Public API (Kotlin interfaces)
  - `laiki-operator-internal`: Internal implementation
  - `laiki-operator-modules`: Extendable modules (ShinyProxy, Crane, Prepuller, AWS, k8s support)
  - `laiki-operator-run`: Entry point (`main.kt:26`)

- **Language**: Kotlin 2.4.0, JVM 21
- **Build**: Maven (use `mvn` commands)
- **Kubernetes**: Uses fabric8 kubernetes-client 7.8.0

## Commands

- Build & deploy: `mvn clean deploy` (Jenkins uses this)
- Validate license headers: `mvn validate license:format`
- Run: `mvn -pl laiki-operator-run package` then `java -jar laiki-operator.jar`

## Pre-commit hooks

- Run `pre-commit run --all-files` to enforce formatting, license headers, and spellchecking

## Key modules

- `ShinyProxyTarget` + `ShinyProxyDeployer`: Deploy Shiny apps
- `CraneTarget` + `CraneDeployer`: Deploy Crane reports
- `PrePullerTarget`: Pre-pull container images
- AWS modules: ECR integration for ShinyProxy

## Workflow pattern

1. Workflows process resources and create targets
2. Deployers execute on targets
3. Preprocessors transform configs before workflows

## License

- Apache 2.0, require header in all source files (exclude YAML/XML/properties)
