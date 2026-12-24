/*******************************************************************************
 * Copyright (c) 2009 Standards for Technology in Automotive Retail and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 * 
 * Contributors:
 *     David Carver - initial API and implementation
 *     Mukul Ghandi - bug 273719
 *     Jesper Moller - bug 281028 - Added test suites for min/max/sum/avg
 *******************************************************************************/
package org.eclipse.wst.xml.xpath2.processor.test;

import junit.framework.Test;
import junit.framework.TestSuite;

public class AllPsychoPathTests {

	public static Test suite() throws Exception {
		TestSuite suite = new TestSuite(
				"Test for org.eclipse.wst.xml.xpath2.processor.test");
		//$JUnit-BEGIN$
		suite.addTestSuite(TestXPath20.class);
		suite.addTestSuite(Bug269833.class);
		suite.addTest(XQTSCatalogTest.suite());
		suite.addTest(XQTSManualTests.suite());
		
		suite.addTestSuite(TestBugs.class);
		suite.addTestSuite(TestMinMax.class);
		suite.addTestSuite(TestSumAvg.class);
		suite.addTestSuite(XPathDecimalFormatTest.class);
		suite.addTestSuite(LiteralUtilsTest.class);
		suite.addTestSuite(RegexTranslatorTest.class);
		suite.addTestSuite(XPathScannerTest.class);
		suite.addTestSuite(DocAvailableTest.class);
		suite.addTestSuite(DateTimeFunctionTest.class);
		suite.addTestSuite(PrefixTest.class);
		suite.addTestSuite(DecimalCastTest.class);
		suite.addTestSuite(FloatDoubleTest.class);
		suite.addTestSuite(UnorderedTest.class);
		suite.addTestSuite(ReverseStepTest.class);
		suite.addTestSuite(IntegerSubtypeCastTest.class);
		suite.addTestSuite(NumericPromotionTest.class);
		suite.addTestSuite(EffectiveBooleanValueTest.class);
		suite.addTestSuite(RoundingTest.class);
		suite.addTestSuite(DateTimeStampTest.class);
		suite.addTestSuite(DistinctValuesIndexOfTest.class);
		suite.addTestSuite(ImplicitTimezoneTest.class);
		suite.addTestSuite(XPath20TypeHelperTest.class);
		suite.addTestSuite(SchemaTypeValueFactoryTest.class);
		suite.addTestSuite(SchemaNormalizedValueTest.class);
		suite.addTestSuite(SchemaQNameValueTest.class);
		suite.addTestSuite(NativeImageMetadataTest.class);
		suite.addTestSuite(XercesXPathProcessorTest.class);
		//suite.addTestSuite(TestWTPDOMXPath2.class);
		suite.addTestSuite(KindTestSITest.class);
		//$JUnit-END$
		return suite;
	}

}
