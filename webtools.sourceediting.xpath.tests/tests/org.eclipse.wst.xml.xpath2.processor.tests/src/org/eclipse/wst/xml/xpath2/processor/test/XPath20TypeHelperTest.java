/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import org.apache.xerces.xs.XSConstants;
import org.apache.xerces.xs.XSSimpleTypeDefinition;
import org.apache.xerces.xs.XSTypeDefinition;
import org.eclipse.wst.xml.xpath2.processor.XPath20TypeHelper;

import junit.framework.TestCase;

/**
 * The Xerces that runs these tests has no XML Schema 1.1 types, so the type
 * definitions are simulated.
 */
public class XPath20TypeHelperTest extends TestCase {

	private static final String XS = "http://www.w3.org/2001/XMLSchema";

	private static final short XERCES_CODE = 47;

	public void testXsd11Types() {
		assertEquals(XPath20TypeHelper.DAYTIMEDURATION_DT, code(type(XS, "dayTimeDuration", null)));
		assertEquals(XPath20TypeHelper.YEARMONTHDURATION_DT, code(type(XS, "yearMonthDuration", null)));
		assertEquals(XPath20TypeHelper.DATETIMESTAMP_DT, code(type(XS, "dateTimeStamp", null)));
	}

	public void testTypesDerivedFromXsd11Types() {
		XSTypeDefinition derived = type("urn:test", "derived", type(XS, "dayTimeDuration", null));
		assertEquals(XPath20TypeHelper.DAYTIMEDURATION_DT, code(derived));
		assertEquals(XPath20TypeHelper.DAYTIMEDURATION_DT, code(type("urn:test", null, derived)));
		assertEquals(XPath20TypeHelper.YEARMONTHDURATION_DT, code(type("urn:test", "derived", type(XS, "yearMonthDuration", null))));
		assertEquals(XPath20TypeHelper.DATETIMESTAMP_DT, code(type(null, "derived", type(XS, "dateTimeStamp", null))));
	}

	public void testOtherTypes() {
		XSTypeDefinition xsInt = type(XS, "int", null);
		assertEquals(XERCES_CODE, code(xsInt));
		assertEquals(XERCES_CODE, code(type("urn:test", "derived", xsInt)));
		// only the name is the one of an XML Schema 1.1 type
		assertEquals(XERCES_CODE, code(type("urn:test", "dayTimeDuration", xsInt)));
	}

	private static short code(XSTypeDefinition type) {
		return XPath20TypeHelper.getXSDTypeShortCode(type);
	}

	private static XSTypeDefinition type(final String namespace, final String name, final XSTypeDefinition base) {
		InvocationHandler handler = new InvocationHandler() {
			public Object invoke(Object proxy, Method method, Object[] args) {
				if (method.getName().equals("getNamespace")) {
					return namespace;
				}
				if (method.getName().equals("getName")) {
					return name;
				}
				if (method.getName().equals("getBaseType")) {
					return base;
				}
				if (method.getName().equals("getBuiltInKind")) {
					return Short.valueOf(XERCES_CODE);
				}
				throw new UnsupportedOperationException(method.getName());
			}
		};
		return (XSTypeDefinition) Proxy.newProxyInstance(XSSimpleTypeDefinition.class.getClassLoader(),
				new Class[] { XSSimpleTypeDefinition.class }, handler);
	}
}
