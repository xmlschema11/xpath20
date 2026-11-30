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
 * Value comparisons promote an integer to the type of the other number, so it
 * is not the other number that loses its fractional part. The W3C test suite
 * has no XPath case for these.
 */
public class NumericPromotionTest extends AbstractPsychoPathTest {

	public void testIntegerAndDecimal() throws Exception {
		assertEquals("true", evaluate("1 lt 1.5"));
		assertEquals("false", evaluate("2 le 1.5"));
		assertEquals("true", evaluate("xs:byte(1) lt 1.5"));
	}

	public void testIntegerAndFloat() throws Exception {
		assertEquals("true", evaluate("1 lt xs:float('1.5')"));
		assertEquals("false", evaluate("1 eq xs:double('1.5')"));
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
