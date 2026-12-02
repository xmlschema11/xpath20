/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.test;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import org.eclipse.wst.xml.xpath2.processor.DefaultDynamicContext;
import org.eclipse.wst.xml.xpath2.processor.DefaultEvaluator;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSDayTimeDuration;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSDuration;

/**
 * A value without a timezone is compared and subtracted as if it had the
 * implicit timezone of the dynamic context.
 */
public class ImplicitTimezoneTest extends AbstractPsychoPathTest {

	private static final XSDuration UTC = new XSDayTimeDuration(0, 0, 0, 0, false);

	private static final XSDuration PLUS_2 = new XSDayTimeDuration(0, 2, 0, 0, false);

	private static final XSDuration MINUS_3_30 = new XSDayTimeDuration(0, 3, 30, 0, true);

	public void testDefault() {
		assertEquals("PT0S", new DefaultDynamicContext(null, null).tz().string_value());
	}

	// the tests use the implicit timezone that the W3C test suite expects
	public void testTimezoneOfTheTests() throws Exception {
		assertEquals("-PT5H", evaluate(null, "xs:string(fn:implicit-timezone())"));
		assertEquals("true", evaluate(null, "xs:dateTime('2020-01-01T00:00:00') eq xs:dateTime('2020-01-01T05:00:00Z')"));
		assertEquals("false", evaluate(null, "xs:dateTime('2020-01-01T00:00:00') eq xs:dateTime('2020-01-01T00:00:00Z')"));
		assertEquals("true", evaluate(null, "xs:dateTime('2020-01-01T00:00:00') eq fn:adjust-dateTime-to-timezone(xs:dateTime('2020-01-01T00:00:00'))"));
	}

	public void testSetter() throws Exception {
		assertEquals("PT2H", evaluate(PLUS_2, "xs:string(fn:implicit-timezone())"));
		assertEquals("PT0S", evaluate(UTC, "xs:string(fn:implicit-timezone())"));
		assertEquals("true", evaluate(UTC, "xs:dateTime('2020-01-01T00:00:00') eq xs:dateTime('2020-01-01T00:00:00Z')"));
		assertEquals("true", evaluate(MINUS_3_30, "xs:dateTime('2020-01-01T00:00:00') eq xs:dateTime('2020-01-01T03:30:00Z')"));
	}

	public void testDateTime() throws Exception {
		assertEquals("true", evaluate(PLUS_2, "xs:dateTime('2020-01-01T12:00:00') eq xs:dateTime('2020-01-01T10:00:00Z')"));
		assertEquals("true", evaluate(PLUS_2, "xs:dateTime('2020-01-01T10:00:00Z') eq xs:dateTime('2020-01-01T12:00:00')"));
		assertEquals("true", evaluate(PLUS_2, "xs:dateTime('2020-01-01T12:00:00') ne xs:dateTime('2020-01-01T12:00:00Z')"));
		assertEquals("true", evaluate(PLUS_2, "xs:dateTime('2020-01-01T12:00:00') lt xs:dateTime('2020-01-01T11:00:00Z')"));
		assertEquals("true", evaluate(PLUS_2, "xs:dateTime('2020-01-01T12:00:00') gt xs:dateTime('2020-01-01T09:00:00Z')"));
		assertEquals("true", evaluate(PLUS_2, "xs:dateTime('2020-01-01T12:00:00') = xs:dateTime('2020-01-01T10:00:00Z')"));
		assertEquals("true", evaluate(PLUS_2, "xs:dateTime('2020-01-01T12:00:00') >= xs:dateTime('2020-01-01T10:00:00Z')"));
	}

	public void testDate() throws Exception {
		assertEquals("true", evaluate(PLUS_2, "xs:date('2020-01-01') eq xs:date('2020-01-01+02:00')"));
		assertEquals("true", evaluate(PLUS_2, "xs:date('2020-01-01') lt xs:date('2020-01-01Z')"));
		assertEquals("true", evaluate(PLUS_2, "xs:date('2020-01-01Z') gt xs:date('2020-01-01')"));
	}

	public void testTime() throws Exception {
		assertEquals("true", evaluate(PLUS_2, "xs:time('12:00:00') eq xs:time('10:00:00Z')"));
		assertEquals("true", evaluate(PLUS_2, "xs:time('12:00:00') lt xs:time('11:00:00Z')"));
		assertEquals("true", evaluate(PLUS_2, "xs:time('12:00:00') gt xs:time('09:00:00Z')"));
	}

	public void testGregorianTypes() throws Exception {
		assertEquals("true", evaluate(PLUS_2, "xs:gYear('2020') eq xs:gYear('2020+02:00')"));
		assertEquals("false", evaluate(PLUS_2, "xs:gYear('2020') eq xs:gYear('2020Z')"));
		assertEquals("true", evaluate(PLUS_2, "xs:gYearMonth('2020-01') eq xs:gYearMonth('2020-01+02:00')"));
		assertEquals("true", evaluate(PLUS_2, "xs:gMonth('--01') eq xs:gMonth('--01+02:00')"));
		assertEquals("true", evaluate(PLUS_2, "xs:gDay('---01') eq xs:gDay('---01+02:00')"));
		assertEquals("true", evaluate(PLUS_2, "xs:gMonthDay('--01-01') eq xs:gMonthDay('--01-01+02:00')"));
		assertEquals("false", evaluate(PLUS_2, "xs:gMonthDay('--01-01') eq xs:gMonthDay('--01-01Z')"));
	}

	public void testSubtraction() throws Exception {
		assertEquals("PT0S", evaluate(PLUS_2, "xs:string(xs:dateTime('2020-01-01T12:00:00') - xs:dateTime('2020-01-01T10:00:00Z'))"));
		assertEquals("PT2H", evaluate(PLUS_2, "xs:string(xs:dateTime('2020-01-01T12:00:00Z') - xs:dateTime('2020-01-01T12:00:00'))"));
		assertEquals("-PT2H", evaluate(PLUS_2, "xs:string(xs:date('2020-01-01') - xs:date('2020-01-01Z'))"));
		assertEquals("PT0S", evaluate(PLUS_2, "xs:string(xs:time('12:00:00') - xs:time('10:00:00Z'))"));
		assertEquals("P1D", evaluate(PLUS_2, "xs:string(xs:dateTime('2020-01-02T00:00:00') - xs:dateTime('2020-01-01T00:00:00'))"));
	}

	// a value without a timezone still has none after an operation with a duration
	public void testDurations() throws Exception {
		assertEquals("2020-01-01T11:00:00", evaluate(PLUS_2, "xs:string(xs:dateTime('2020-01-01T12:00:00') - xs:dayTimeDuration('PT1H'))"));
		assertEquals("2020-01-01T13:00:00", evaluate(PLUS_2, "xs:string(xs:dateTime('2020-01-01T12:00:00') + xs:dayTimeDuration('PT1H'))"));
		assertEquals("2019-12-31", evaluate(PLUS_2, "xs:string(xs:date('2020-01-01') - xs:dayTimeDuration('P1D'))"));
	}

	public void testFunctions() throws Exception {
		assertEquals("1", evaluate(PLUS_2, "fn:count(fn:distinct-values((xs:dateTime('2020-01-01T12:00:00'), xs:dateTime('2020-01-01T10:00:00Z'))))"));
		assertEquals("2", evaluate(PLUS_2, "fn:index-of((xs:date('2020-01-01Z'), xs:date('2020-01-01+02:00')), xs:date('2020-01-01'))"));
		assertEquals("2020-01-01T11:00:00Z", evaluate(PLUS_2, "xs:string(fn:max((xs:dateTime('2020-01-01T12:00:00'), xs:dateTime('2020-01-01T11:00:00Z'))))"));
	}

	// the current date and time are the real ones, written in the implicit timezone
	public void testCurrentDateTime() throws Exception {
		XSDuration[] timezones = { UTC, PLUS_2, MINUS_3_30 };
		for (int i = 0; i < timezones.length; i++) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
			format.setTimeZone(TimeZone.getTimeZone("UTC"));
			String elapsed = "(fn:current-dateTime() - xs:dateTime('" + format.format(new Date()) + "'))";
			assertEquals("true", evaluate(timezones[i], elapsed + " ge xs:dayTimeDuration('PT0S') and " + elapsed + " lt xs:dayTimeDuration('PT1M')"));
			assertEquals("true", evaluate(timezones[i], "fn:timezone-from-dateTime(fn:current-dateTime()) eq fn:implicit-timezone()"));
			assertEquals("true", evaluate(timezones[i], "fn:timezone-from-date(fn:current-date()) eq fn:implicit-timezone()"));
			assertEquals("true", evaluate(timezones[i], "fn:timezone-from-time(fn:current-time()) eq fn:implicit-timezone()"));
			assertEquals("true", evaluate(timezones[i], "fn:day-from-date(fn:current-date()) eq fn:day-from-dateTime(fn:current-dateTime())"));
			assertEquals("true", evaluate(timezones[i], "fn:hours-from-time(fn:current-time()) eq fn:hours-from-dateTime(fn:current-dateTime())"));
			assertEquals("true", evaluate(timezones[i], "fn:minutes-from-time(fn:current-time()) eq fn:minutes-from-dateTime(fn:current-dateTime())"));
		}
	}

	// the implicit timezone has no effect when no value or every value has a timezone
	public void testSameKindOfValues() throws Exception {
		assertEquals("true", evaluate(PLUS_2, "xs:dateTime('2020-01-01T12:00:00') eq xs:dateTime('2020-01-01T12:00:00')"));
		assertEquals("true", evaluate(PLUS_2, "xs:dateTime('2020-01-01T12:00:00Z') eq xs:dateTime('2020-01-01T13:00:00+01:00')"));
		assertEquals("true", evaluate(PLUS_2, "xs:date('2020-01-01') lt xs:date('2020-01-02')"));
		assertEquals("true", evaluate(PLUS_2, "xs:gMonthDay('--12-25-14:00') eq xs:gMonthDay('--12-26+10:00')"));
		assertEquals("false", evaluate(PLUS_2, "xs:gMonthDay('--01-01Z') eq xs:gMonthDay('--01-01+02:00')"));
	}

	private String evaluate(XSDuration implicitTimezone, String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DefaultDynamicContext dc = setupDynamicContext(null);
		if (implicitTimezone != null) {
			dc.set_implicit_timezone(implicitTimezone);
		}
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
