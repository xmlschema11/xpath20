/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.test;

import junit.framework.Test;
import junit.framework.TestSuite;

import org.eclipse.wst.xml.xpath2.processor.testsuite.core.CondExprTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.BooleanEqualTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.LiteralsTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.AxesTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.XQueryCommentTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.QuantExprTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.ExternalContextExprTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.InternalContextExprTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.SeqExprInstanceOfTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.SeqExprCastableTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.NameTestTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.PredicatesTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.core.SeqExprCastTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.ContextLastFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.ResolveURIFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.StaticBaseURIFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.ContextCurrentDateFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.StringLengthFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.NodeNumberFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.InScopePrefixesFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.BaseURIFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.SeqDeepEqualFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.NodeRootFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.ContextCurrentDatetimeFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.NameFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.SeqBooleanFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.NodeLocalNameFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.StringFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.ContextImplicitTimezoneFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.SeqMINFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.ContextPositionFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.ContextCurrentTimeFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.TraceFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.NodeNamespaceURIFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.ABSFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.NodeLangFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.SeqIDREFFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.SeqMAXFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.NormalizeSpaceFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.MatchesFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.SeqIDFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.functions.ResolveQNameFuncTest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.schema.SeqExprCastSITest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.schema.UserDefinedSITest;
import org.eclipse.wst.xml.xpath2.processor.testsuite.schema.MiscFunctionsTest;

/**
 * The cases of the W3C XQuery Test Suite that need a hand-written test:
 * XQTSCatalogTest runs the other ones.
 */
public class XQTSManualTests {

	public static Test suite() {
		TestSuite suite = new TestSuite("XQTS cases with a hand-written test");
		suite.addTestSuite(CondExprTest.class);
		suite.addTestSuite(BooleanEqualTest.class);
		suite.addTestSuite(LiteralsTest.class);
		suite.addTestSuite(AxesTest.class);
		suite.addTestSuite(XQueryCommentTest.class);
		suite.addTestSuite(QuantExprTest.class);
		suite.addTestSuite(ExternalContextExprTest.class);
		suite.addTestSuite(InternalContextExprTest.class);
		suite.addTestSuite(SeqExprInstanceOfTest.class);
		suite.addTestSuite(SeqExprCastableTest.class);
		suite.addTestSuite(NameTestTest.class);
		suite.addTestSuite(PredicatesTest.class);
		suite.addTestSuite(SeqExprCastTest.class);
		suite.addTestSuite(ContextLastFuncTest.class);
		suite.addTestSuite(ResolveURIFuncTest.class);
		suite.addTestSuite(StaticBaseURIFuncTest.class);
		suite.addTestSuite(ContextCurrentDateFuncTest.class);
		suite.addTestSuite(StringLengthFuncTest.class);
		suite.addTestSuite(NodeNumberFuncTest.class);
		suite.addTestSuite(InScopePrefixesFuncTest.class);
		suite.addTestSuite(BaseURIFuncTest.class);
		suite.addTestSuite(SeqDeepEqualFuncTest.class);
		suite.addTestSuite(NodeRootFuncTest.class);
		suite.addTestSuite(ContextCurrentDatetimeFuncTest.class);
		suite.addTestSuite(NameFuncTest.class);
		suite.addTestSuite(SeqBooleanFuncTest.class);
		suite.addTestSuite(NodeLocalNameFuncTest.class);
		suite.addTestSuite(StringFuncTest.class);
		suite.addTestSuite(ContextImplicitTimezoneFuncTest.class);
		suite.addTestSuite(SeqMINFuncTest.class);
		suite.addTestSuite(ContextPositionFuncTest.class);
		suite.addTestSuite(ContextCurrentTimeFuncTest.class);
		suite.addTestSuite(TraceFuncTest.class);
		suite.addTestSuite(NodeNamespaceURIFuncTest.class);
		suite.addTestSuite(ABSFuncTest.class);
		suite.addTestSuite(NodeLangFuncTest.class);
		suite.addTestSuite(SeqIDREFFuncTest.class);
		suite.addTestSuite(SeqMAXFuncTest.class);
		suite.addTestSuite(NormalizeSpaceFuncTest.class);
		suite.addTestSuite(MatchesFuncTest.class);
		suite.addTestSuite(SeqIDFuncTest.class);
		suite.addTestSuite(ResolveQNameFuncTest.class);
		suite.addTestSuite(SeqExprCastSITest.class);
		suite.addTestSuite(UserDefinedSITest.class);
		suite.addTestSuite(MiscFunctionsTest.class);
		return suite;
	}
}
