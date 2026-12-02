/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.test;

import java.util.TimeZone;

import org.eclipse.wst.xml.xpath2.processor.DefaultEvaluator;
import org.eclipse.wst.xml.xpath2.processor.DynamicContext;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;

/**
 * The W3C test suite runs in the time zone of the machine, which is UTC on
 * the CI, and its fn:dateTime cases use recent dates.
 */
public class DateTimeFunctionTest extends AbstractPsychoPathTest {

	public void testDefaultTimeZone() throws Exception {
		TimeZone saved = TimeZone.getDefault();
		TimeZone.setDefault(TimeZone.getTimeZone("Europe/Rome"));
		try {
			assertEquals("true", evaluate("fn:dateTime(xs:date('2005-07-06'), xs:time('10:30:00')) eq xs:dateTime('2005-07-06T10:30:00')"));
		} finally {
			TimeZone.setDefault(saved);
		}
	}

	public void testDateBefore1582() throws Exception {
		assertEquals("true", evaluate("fn:dateTime(xs:date('0001-01-01Z'), xs:time('01:02:03Z')) eq xs:dateTime('0001-01-01T01:02:03Z')"));
	}

	public void testDateBeforeCommonEra() throws Exception {
		assertEquals("-0001-12-31T12:00:00Z", evaluate("fn:dateTime(xs:date('-0001-12-31Z'), xs:time('12:00:00Z'))"));
	}

	// 24:00:00 is the next day only in an xs:dateTime
	public void testTimeAtMidnight() throws Exception {
		assertEquals("true", evaluate("xs:time('24:00:00') eq xs:time('00:00:00')"));
		assertEquals("true", evaluate("xs:time('24:00:00+01:00') eq xs:time('00:00:00+01:00')"));
		assertEquals("true", evaluate("xs:time('24:00:00') lt xs:time('00:00:01')"));
		assertEquals("false", evaluate("xs:time('23:59:59') lt xs:time('24:00:00')"));
		assertEquals("PT0S", evaluate("xs:string(xs:time('24:00:00') - xs:time('00:00:00'))"));
		assertEquals("-PT23H59M59S", evaluate("xs:string(xs:time('24:00:00') - xs:time('23:59:59'))"));
		assertEquals("true", evaluate("xs:dateTime('2020-01-01T24:00:00') eq xs:dateTime('2020-01-02T00:00:00')"));
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
