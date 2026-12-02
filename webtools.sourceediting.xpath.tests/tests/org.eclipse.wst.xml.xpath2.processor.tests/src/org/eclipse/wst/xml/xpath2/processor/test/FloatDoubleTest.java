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
 * The W3C test suite only compares xs:float(1.01) with xs:double(1.01) in
 * fn:deep-equal: as xs:double, the first one is 1.0099999904632568.
 */
public class FloatDoubleTest extends AbstractPsychoPathTest {

	public void testValueComparisons() throws Exception {
		assertEquals("false", evaluate("xs:float(1.01) eq xs:double(1.01)"));
		assertEquals("false", evaluate("xs:double(1.01) eq xs:float(1.01)"));
		assertEquals("true", evaluate("xs:float(1.01) lt xs:double(1.01)"));
		assertEquals("true", evaluate("xs:double(1.01) gt xs:float(1.01)"));
		assertEquals("true", evaluate("xs:float(1.5) eq xs:double(1.5)"));
	}

	public void testCast() throws Exception {
		assertEquals("1.0099999904632568", evaluate("xs:double(xs:float(1.01))"));
	}

	public void testDistinctValues() throws Exception {
		assertEquals("2", evaluate("fn:count(fn:distinct-values((xs:float(1.01), xs:double(1.01))))"));
	}

	// the operands must not be rounded through their text
	public void testAllTheDigitsAreKept() throws Exception {
		assertEquals("true", evaluate("xs:double('0.10000000149011612') eq xs:double('0.10000000149011612')"));
		assertEquals("false", evaluate("xs:double('0.10000000149011612') gt xs:double('0.10000000149011612')"));
		assertEquals("true", evaluate("xs:float('0.1') eq xs:double('0.10000000149011612')"));
		assertEquals("true", evaluate("xs:float('0.012345678') eq xs:float('0.012345678')"));
		assertEquals("false", evaluate("xs:float('0.012345678') lt xs:float('0.012345678')"));
		assertEquals("false", evaluate("0e0 eq 1e-20"));
		assertEquals("true", evaluate("0e0 lt 1e-20"));
		assertEquals("true", evaluate("xs:double('0.10000000149011612') - xs:double('0.10000000149011612') eq 0e0"));
	}

	public void testStringValue() throws Exception {
		assertEquals("1.5E-7", evaluate("xs:string(1.5e-7)"));
		assertEquals("0.30000000000000004", evaluate("xs:string(xs:double('0.30000000000000004'))"));
		assertEquals("true", evaluate("xs:double(xs:string(xs:double('0.10000000149011612'))) eq xs:double('0.10000000149011612')"));
		assertEquals("1.0E6", evaluate("xs:string(xs:float('1000000'))"));
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
