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
 * fn:distinct-values and fn:index-of compare with eq the values of every type
 * that has it, like the dates and the binary types.
 */
public class DistinctValuesIndexOfTest extends AbstractPsychoPathTest {

	public void testDistinctDatesAndTimes() throws Exception {
		assertEquals("2", evaluate("fn:count(fn:distinct-values((xs:date('2020-01-01'), xs:date('2020-01-01'), xs:date('2020-01-02'))))"));
		assertEquals("1", evaluate("fn:count(fn:distinct-values((xs:dateTime('2020-01-01T00:00:00Z'), xs:dateTime('2020-01-01T01:00:00+01:00'))))"));
		assertEquals("1", evaluate("fn:count(fn:distinct-values((xs:time('10:00:00'), xs:time('10:00:00'))))"));
		assertEquals("2", evaluate("fn:count(fn:distinct-values((xs:gYear('2020'), xs:gYear('2020'), xs:gYear('2021'))))"));
		assertEquals("1", evaluate("fn:count(fn:distinct-values((xs:gMonthDay('--01-02'), xs:gMonthDay('--01-02'))))"));
	}

	public void testDistinctBinaryValuesAndQNames() throws Exception {
		assertEquals("1", evaluate("fn:count(fn:distinct-values((xs:hexBinary('0A'), xs:hexBinary('0a'))))"));
		assertEquals("1", evaluate("fn:count(fn:distinct-values((xs:base64Binary('AAAA'), xs:base64Binary('AAAA'))))"));
		assertEquals("1", evaluate("fn:count(fn:distinct-values((xs:QName('xs:a'), xs:QName('xs:a'))))"));
	}

	// eq is not defined between these types, so their values are distinct
	public void testValuesOfDifferentTypesAreDistinct() throws Exception {
		assertEquals("2", evaluate("fn:count(fn:distinct-values((xs:date('2020-01-01'), xs:dateTime('2020-01-01T00:00:00'))))"));
		assertEquals("2", evaluate("fn:count(fn:distinct-values((xs:hexBinary('00'), xs:base64Binary('AA=='))))"));
		assertEquals("3", evaluate("fn:count(fn:distinct-values((xs:date('2020-01-01'), '2020-01-01', 1, xs:date('2020-01-01'))))"));
	}

	public void testIndexOf() throws Exception {
		assertEquals("1 3", indexOf("(xs:date('2020-01-01'), xs:date('2020-01-02'), xs:date('2020-01-01')), xs:date('2020-01-01')"));
		assertEquals("1 4", indexOf("(xs:time('10:00:00Z'), 'a', 1, xs:time('11:00:00+01:00')), xs:time('10:00:00Z')"));
		assertEquals("2", indexOf("(xs:hexBinary('0A'), xs:gYear('2020')), xs:gYear('2020')"));
		assertEquals("", indexOf("(xs:date('2020-01-01'), '2020-01-01'), xs:dateTime('2020-01-01T00:00:00')"));
	}

	private String indexOf(String arguments) throws Exception {
		return evaluate("fn:string-join(for $i in fn:index-of(" + arguments + ") return xs:string($i), ' ')");
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
