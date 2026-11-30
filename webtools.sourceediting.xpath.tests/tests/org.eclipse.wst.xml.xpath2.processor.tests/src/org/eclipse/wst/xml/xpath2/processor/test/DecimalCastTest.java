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
 * The W3C test suite only casts INF to xs:decimal, and never casts strings
 * with spaces around the value.
 */
public class DecimalCastTest extends AbstractPsychoPathTest {

	public void testDoubleSpecialValues() throws Exception {
		assertEquals("FOCA0002", evaluate("xs:decimal(xs:double('-INF'))"));
		assertEquals("FOCA0002", evaluate("xs:decimal(xs:double('NaN'))"));
	}

	public void testFloatSpecialValues() throws Exception {
		assertEquals("FOCA0002", evaluate("xs:decimal(xs:float('-INF'))"));
		assertEquals("FOCA0002", evaluate("xs:decimal(xs:float('NaN'))"));
	}

	public void testSpecialValueStrings() throws Exception {
		assertEquals("FORG0001", evaluate("xs:decimal('INF')"));
		assertEquals("FORG0001", evaluate("xs:decimal('NaN')"));
		assertEquals("FORG0001", evaluate("xs:decimal(xs:untypedAtomic('INF'))"));
	}

	public void testSpaces() throws Exception {
		assertEquals("1.5", evaluate("xs:decimal(' 1.5 ')"));
		assertEquals("15", evaluate("xs:integer(' 15 ')"));
	}

	public void testInvalidDecimalStrings() throws Exception {
		assertEquals("FORG0001", evaluate("xs:decimal('1.5e3')"));
		assertEquals("FORG0001", evaluate("xs:decimal('.')"));
		assertEquals("FORG0001", evaluate("xs:decimal('1 5')"));
		assertEquals("FORG0001", evaluate("xs:decimal('\u0661')"));
	}

	public void testInvalidIntegerStrings() throws Exception {
		assertEquals("FORG0001", evaluate("xs:integer('1.5')"));
		assertEquals("FORG0001", evaluate("xs:integer('1 5')"));
		assertEquals("FORG0001", evaluate("xs:integer('\u0661')"));
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		try {
			return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
		} catch (DynamicError ex) {
			return ex.code();
		}
	}
}
