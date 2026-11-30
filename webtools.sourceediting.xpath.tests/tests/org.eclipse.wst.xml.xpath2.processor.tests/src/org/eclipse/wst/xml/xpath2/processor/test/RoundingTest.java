/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.test;

import org.eclipse.wst.xml.xpath2.processor.DefaultEvaluator;
import org.eclipse.wst.xml.xpath2.processor.DynamicContext;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;

/**
 * The rounding functions return an xs:integer for an xs:integer argument.
 * The W3C test suite checks this only for fn:abs.
 */
public class RoundingTest extends AbstractPsychoPathTest {

	public void testIntegerResult() throws Exception {
		assertEquals("true", evaluate("floor(5) instance of xs:integer"));
		assertEquals("true", evaluate("ceiling(xs:byte(5)) instance of xs:integer"));
		assertEquals("true", evaluate("round(-5) instance of xs:integer"));
		assertEquals("true", evaluate("round-half-to-even(5) instance of xs:integer"));
		assertEquals("35600", evaluate("round-half-to-even(35650, -2)"));
		assertEquals("true", evaluate("round-half-to-even(35650, -2) instance of xs:integer"));
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
