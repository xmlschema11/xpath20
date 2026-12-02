/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.test;

import org.apache.xerces.xs.XSConstants;
import org.eclipse.wst.xml.xpath2.processor.internal.types.AnyType;
import org.eclipse.wst.xml.xpath2.processor.internal.types.SchemaTypeValueFactory;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSDouble;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSFloat;

import junit.framework.TestCase;

/**
 * The typed value of a node comes from a value that the schema accepted.
 */
public class SchemaTypeValueFactoryTest extends TestCase {

	// +INF is accepted since XSD 1.1
	public void testInfinities() {
		assertEquals("INF", doubleValue("INF"));
		assertEquals("INF", doubleValue("+INF"));
		assertEquals("-INF", doubleValue("-INF"));
		assertEquals("INF", floatValue("INF"));
		assertEquals("INF", floatValue("+INF"));
		assertEquals("-INF", floatValue("-INF"));
	}

	public void testOtherNumbers() {
		assertEquals("NaN", doubleValue("NaN"));
		assertEquals("1.5", doubleValue("1.5"));
		assertEquals("-1.5", doubleValue("-1.5E0"));
		assertEquals("NaN", floatValue("NaN"));
		assertEquals("1.5", floatValue("1.5"));
		assertEquals("-1.5", floatValue("-1.5E0"));
	}

	private static String doubleValue(String text) {
		AnyType value = SchemaTypeValueFactory.newSchemaTypeValue(XSConstants.DOUBLE_DT, text);
		assertTrue(value instanceof XSDouble);
		return value.string_value();
	}

	private static String floatValue(String text) {
		AnyType value = SchemaTypeValueFactory.newSchemaTypeValue(XSConstants.FLOAT_DT, text);
		assertTrue(value instanceof XSFloat);
		return value.string_value();
	}
}
