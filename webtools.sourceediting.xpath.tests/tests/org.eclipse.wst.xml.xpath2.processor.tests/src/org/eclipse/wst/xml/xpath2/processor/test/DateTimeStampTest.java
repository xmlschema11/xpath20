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
import org.eclipse.wst.xml.xpath2.processor.XPath20TypeHelper;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;
import org.eclipse.wst.xml.xpath2.processor.internal.types.AnyType;
import org.eclipse.wst.xml.xpath2.processor.internal.types.SchemaTypeValueFactory;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSDateTimeStamp;

/**
 * xs:dateTimeStamp comes from XSD 1.1, so the W3C test suite doesn't know it:
 * it is an xs:dateTime that always has a timezone.
 */
public class DateTimeStampTest extends AbstractPsychoPathTest {

	public void testConstructor() throws Exception {
		assertEquals("2020-01-01T10:00:00Z", evaluate("xs:string(xs:dateTimeStamp('2020-01-01T10:00:00Z'))"));
		assertEquals("2020-01-01T10:00:00+02:00", evaluate("xs:string(xs:dateTimeStamp(xs:dateTime('2020-01-01T10:00:00+02:00')))"));
		assertEquals("2020-01-01T00:00:00Z", evaluate("xs:string(xs:date('2020-01-01Z') cast as xs:dateTimeStamp)"));
		assertEquals("true", evaluate("xs:dateTimeStamp('2020-01-01T10:00:00Z') instance of xs:dateTimeStamp"));
		assertEquals("0", evaluate("fn:count(xs:dateTimeStamp(()))"));
	}

	public void testTheTimezoneIsRequired() throws Exception {
		assertEquals("true", evaluate("'2020-01-01T10:00:00Z' castable as xs:dateTimeStamp"));
		assertEquals("false", evaluate("'2020-01-01T10:00:00' castable as xs:dateTimeStamp"));
		assertEquals("true", evaluate("xs:dateTime('2020-01-01T10:00:00Z') castable as xs:dateTimeStamp"));
		assertEquals("false", evaluate("xs:dateTime('2020-01-01T10:00:00') castable as xs:dateTimeStamp"));
		assertEquals("false", evaluate("xs:date('2020-01-01') castable as xs:dateTimeStamp"));
		assertEquals("false", evaluate("12 castable as xs:dateTimeStamp"));
	}

	public void testItIsADateTime() throws Exception {
		assertEquals("true", evaluate("xs:dateTimeStamp('2020-01-01T10:00:00Z') instance of xs:dateTime"));
		assertEquals("false", evaluate("xs:dateTime('2020-01-01T10:00:00Z') instance of xs:dateTimeStamp"));
		assertEquals("2020", evaluate("fn:year-from-dateTime(xs:dateTimeStamp('2020-01-01T10:00:00Z'))"));
		assertEquals("true", evaluate("xs:dateTimeStamp('2020-01-01T10:00:00Z') eq xs:dateTime('2020-01-01T11:00:00+01:00')"));
		assertEquals("true", evaluate("xs:dateTime('2020-01-01T10:00:00Z') lt xs:dateTimeStamp('2020-01-01T10:00:01Z')"));
		assertEquals("true", evaluate("xs:dateTimeStamp('2020-01-01T10:00:00Z') = xs:dateTime('2020-01-01T10:00:00Z')"));
		assertEquals("true", evaluate("xs:dateTimeStamp('2020-01-01T11:00:00Z') - xs:dateTimeStamp('2020-01-01T10:00:00Z') eq xs:dayTimeDuration('PT1H')"));
		assertEquals("2021-01-01T00:00:00Z", evaluate("xs:string(fn:max((xs:dateTimeStamp('2020-01-01T00:00:00Z'), xs:dateTime('2021-01-01T00:00:00Z'))))"));
	}

	// an operation gives a new xs:dateTime, as it does for the other derived types
	public void testOperationsGiveADateTime() throws Exception {
		assertEquals("false", evaluate("(xs:dateTimeStamp('2020-01-01T10:00:00Z') + xs:dayTimeDuration('PT1H')) instance of xs:dateTimeStamp"));
		assertEquals("2020-01-01T11:00:00Z", evaluate("xs:string(xs:dateTimeStamp('2020-01-01T10:00:00Z') + xs:dayTimeDuration('PT1H'))"));
	}

	// the typed value of a node whose type is xs:dateTimeStamp
	public void testSchemaTypeValue() {
		AnyType value = SchemaTypeValueFactory.newSchemaTypeValue(XPath20TypeHelper.DATETIMESTAMP_DT, "2020-01-01T10:00:00Z");
		assertTrue(value instanceof XSDateTimeStamp);
		assertEquals("2020-01-01T10:00:00Z", value.string_value());
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
