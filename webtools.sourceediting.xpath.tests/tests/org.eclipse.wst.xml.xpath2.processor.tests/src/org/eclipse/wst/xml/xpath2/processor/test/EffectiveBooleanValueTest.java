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
 * The effective boolean value of a negative zero is false, as for a zero.
 */
public class EffectiveBooleanValueTest extends AbstractPsychoPathTest {

	public void testNegativeZero() throws Exception {
		assertEquals("false", evaluate("boolean(-0.0e0)"));
		assertEquals("false", evaluate("boolean(xs:float('-0'))"));
		assertEquals("true", evaluate("not(xs:double('-0'))"));
		assertEquals("0", evaluate("if (-0.0e0) then 1 else 0"));
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
