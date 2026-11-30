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
import org.eclipse.wst.xml.xpath2.processor.DynamicError;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;

/**
 * A cast to a subtype of xs:integer is a cast to xs:integer followed by a check
 * of the range. The W3C test suite has no XPath case for these.
 */
public class IntegerSubtypeCastTest extends AbstractPsychoPathTest {

	public void testNumbersAreTruncated() throws Exception {
		assertEquals("3", evaluate("xs:byte(3.7)"));
		assertEquals("-3", evaluate("xs:byte(-3.7)"));
		assertEquals("255", evaluate("xs:unsignedByte(xs:double('255.9'))"));
	}

	public void testWhitespaceIsCollapsed() throws Exception {
		assertEquals("12", evaluate("xs:short(' 12 ')"));
	}

	public void testTypesWithoutCast() throws Exception {
		assertEquals("XPTY0004", evaluate("xs:int(xs:date('2000-01-01'))"));
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		try {
			return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
		} catch (DynamicError e) {
			return e.code();
		}
	}
}
