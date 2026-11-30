# XPath 2.0
An [XPath 2.0](https://www.w3.org/TR/xpath20) processor for Java, used by [xmlschema11/parser](https://github.com/xmlschema11/parser) for XML Schema 1.1 assertions and type alternatives.
It can be used as a general purpose XPath 2.0 processor as well.

Other libraries on Maven Central contain the same classes as this processor: see [what to do](https://github.com/xmlschema11/parser/blob/main/CLASSPATH.md#other-copies-of-the-same-classes) when one of them is on the class path too.

This repository is a fork of https://github.com/xercesj/xpath20, with its full history.

The contents of this repository, are derived from following <a href="https://projects.eclipse.org/projects/webtools">Eclipse WTP</a> git repositories (where, the original development 
of this XPath 2.0 processor used to take place):<br/>
webtools.sourceediting.xpath (branch 'R3_2_maintenance'),
webtools.sourceediting.xpath.tests (the java code is derived from branch 'R3_2_xpath2_14unittests'. whereas, the input and expected output files for the test cases are derived from 'master' branch).

Those repositories were hosted at git.eclipse.org, which is no longer available.
Between 2017 and 2018 they were merged into the main webtools.sourceediting repository,
which is now https://github.com/eclipse-sourceediting/sourceediting:
their master branches, with their history, are in its `xpath` directory,
but the branches mentioned above were not carried over.
Those branches can still be read in the mirrors of the old repositories:
https://eclipse.googlesource.com/sourceediting/webtools.sourceediting.xpath and
https://eclipse.googlesource.com/sourceediting/webtools.sourceediting.xpath.tests.

The XPath 2.0 processor, hosted on this repository, supports Java 1.7 and above.

This XPath 2.0 processor, was originally designed and developed by Andrea Bittau, which he donated to <a href="https://www.eclipse.org">Eclipse Foundation</a>.
The XPath 2.0 processor, was later somewhat improved at Eclipse Foundation, to bring its compliance as with the W3C XPath 2.0 test suite.
