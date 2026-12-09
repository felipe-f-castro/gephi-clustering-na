# Gephi catalog submission preparation

This is a staging branch, not a fork of the official repository and not an approved plugin. It uses the official master root POM for Gephi 0.11.4, with one module added. The original main branch and its installer are unchanged.

## Transfer to the official fork

1. Fork https://github.com/gephi/gephi-plugins from master, keeping the fork synced with upstream/master.
2. Copy only modules/ClusteringNA from this branch into the fork. In the fork root pom.xml add this entry to the modules list:

```xml
<!-- name: Clustering Coefficient (NA) -->
<!-- origin: fork (felipe-f-castro/gephi-plugins) -->
<!-- status: active -->
<module>modules/ClusteringNA</module>
```

3. With JDK 17 and Maven, run `mvn clean package`, `mvn install`, then `.github/contract-tests/run.sh modules/ClusteringNA`. Open Gephi with `mvn org.gephi:gephi-maven-plugin:run`, and follow the module README's manual test.
4. Commit only the new module and root POM addition. Open a PR into gephi/gephi-plugins:master-forge, enabling maintainer edits. Do not include this staging guide or build binaries.
5. Use the template below, checking remaining boxes only after the corresponding verification.

## Proposed PR

Title: Add Clustering Coefficient (NA) statistics plugin

### New plugin or plugin update?

- [x] New Plugin
- [ ] Update

### What is the purpose of this plugin?

Gephi's native local clustering metric displays zero for some nodes with fewer than two distinct neighbors. This plugin makes undefined values explicit as NA while preserving genuine zeros. It provides a separate numeric column (null for undefined values), reports a mean over defined nodes, and recalculates values after graph changes or filtering. It does not replace or modify the native metric. Directed clustering uses the documented weak-neighborhood arc-density convention.

### How to test your plugin in Gephi?

1. Create an undirected three-node path A—B—C and run Statistics → Clustering Coefficient (NA). The display values should be NA, 0.0, NA. The numeric values should be null, 0.0, null.
2. Add A—C and rerun; all three values should be 1.0.
3. Remove A—C and B—C and rerun; all three values and the mean should be NA.
4. Apply a filter and rerun to confirm that hidden nodes are cleared.

### Checklist before submission

- [ ] Synced with upstream master.
- [ ] Built and tested the plugin successfully locally (official Maven build, integration and SPI tests pending).
- [x] Added author and Apache 2.0 license metadata in pom.xml.
- [ ] Verified final fork PR contains no unnecessary files.
- [x] Added JUnit tests for the algorithm and graph attribute recalculation.

Original dependency-free algorithm tests passed using javac and java before preparing this branch. Full build and new JUnit/SPI tests have not yet been executed in this environment.
