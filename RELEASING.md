# Releasing on Maven Central

The [Release workflow](.github/workflows/release.yml) publishes `io.github.xmlschema11:xpath20`: see the [instructions shared by the xmlschema11 repositories](https://github.com/xmlschema11/.github/blob/main/RELEASING.md).

## Checking a release

To build the same jars of a release, check out its tag and run this with Java 8 and with the Ant version used for the release (see the `Ant-Version` line in the manifest of the released jar):
```
ANT_OPTS=-Duser.timezone=UTC ant jar -Dversion=<version>
```
Then compare the `.sha512` files in `build/dist` with the ones of the GitHub release.
