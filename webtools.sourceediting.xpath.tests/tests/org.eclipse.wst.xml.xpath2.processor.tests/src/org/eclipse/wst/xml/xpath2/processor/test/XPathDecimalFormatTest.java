/*******************************************************************************
 * Copyright (c) 2009 Standards for Technology in Automotive Retail and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 * 
 * Contributors:
 *     David Carver - initial API and implementation
 *     Jesper Steen Moller - bug 283404 - added locale sensitivity test
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.test;

import java.util.Locale;

import org.eclipse.wst.xml.xpath2.processor.internal.types.XPathDecimalFormat;

import junit.framework.TestCase;

public class XPathDecimalFormatTest extends TestCase {

	private static final String DOUBLE_FORMAT = "0.################E0";
	private static final String FLOAT_FORMAT = "0.#######E0";

	public void testDoublePositiveInfinity() {
		XPathDecimalFormat format = new XPathDecimalFormat(DOUBLE_FORMAT);
		Double value = Double.POSITIVE_INFINITY;
		String result = format.xpathFormat(value);
		assertEquals("Unexpected XPath format String:", "INF", result);
	}
	
	public void testDoubleNegativeInfinity() {
		XPathDecimalFormat format = new XPathDecimalFormat(DOUBLE_FORMAT);
		Double value = Double.NEGATIVE_INFINITY;
		String result = format.xpathFormat(value);
		assertEquals("Unexpected XPath format string:", "-INF", result);
	}
	
	public void testFloatPositiveInfinity() {
		XPathDecimalFormat format = new XPathDecimalFormat(FLOAT_FORMAT);
		Float value = Float.POSITIVE_INFINITY;
		String result = format.xpathFormat(value);
		assertEquals("Unexpected XPath format string:", "INF", result);
	}
	
	public void testFloatNegativeInfinity() {
		XPathDecimalFormat format = new XPathDecimalFormat(FLOAT_FORMAT);
		Float value = Float.NEGATIVE_INFINITY;
		String result = format.xpathFormat(value);
		assertEquals("Unexpected XPath format string:", "-INF", result);
	}

	// the text has all the digits that are needed to get the same number back, and no more
	public void testDigits() {
		XPathDecimalFormat format = new XPathDecimalFormat(DOUBLE_FORMAT);
		assertEquals("0.1", format.xpathFormat(Double.valueOf(0.1)));
		assertEquals("0.30000000000000004", format.xpathFormat(Double.valueOf(0.1 + 0.2)));
		assertEquals("0.10000000149011612", format.xpathFormat(Double.valueOf(0.1f)));
		assertEquals("-100", format.xpathFormat(Double.valueOf(-100)));
		format = new XPathDecimalFormat(FLOAT_FORMAT);
		assertEquals("0.1", format.xpathFormat(Float.valueOf(0.1f)));
		assertEquals("0.012345678", format.xpathFormat(Float.valueOf(0.012345678f)));
		assertEquals("123456.79", format.xpathFormat(Float.valueOf(123456.79f)));
	}

	// the exponent is used below 0.000001 and from 1000000
	public void testExponent() {
		XPathDecimalFormat format = new XPathDecimalFormat(DOUBLE_FORMAT);
		assertEquals("0.000001", format.xpathFormat(Double.valueOf(1e-6)));
		assertEquals("9.9E-7", format.xpathFormat(Double.valueOf(9.9e-7)));
		assertEquals("1.0E-20", format.xpathFormat(Double.valueOf(1e-20)));
		assertEquals("-1.5E-7", format.xpathFormat(Double.valueOf(-1.5e-7)));
		assertEquals("999999.5", format.xpathFormat(Double.valueOf(999999.5)));
		assertEquals("1.0E6", format.xpathFormat(Double.valueOf(1e6)));
		assertEquals("1.25E10", format.xpathFormat(Double.valueOf(1.25e10)));
		format = new XPathDecimalFormat(FLOAT_FORMAT);
		assertEquals("0.000001", format.xpathFormat(Float.valueOf(1e-6f)));
		assertEquals("1.0E-20", format.xpathFormat(Float.valueOf(1e-20f)));
		assertEquals("1.0E6", format.xpathFormat(Float.valueOf(1e6f)));
		assertEquals("-1.5E7", format.xpathFormat(Float.valueOf(-1.5e7f)));
	}

	public void testLocaleInsensitivity() {
		Locale.setDefault(Locale.GERMAN);
		XPathDecimalFormat format = new XPathDecimalFormat(FLOAT_FORMAT);
		Float value = Float.valueOf(1.2f);
		String result = format.xpathFormat(value);
		assertEquals("Unexpected XPath format string:", "1.2", result);
	}

}
