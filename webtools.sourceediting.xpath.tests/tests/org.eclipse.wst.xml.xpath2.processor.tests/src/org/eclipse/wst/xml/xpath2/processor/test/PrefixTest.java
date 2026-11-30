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
import org.eclipse.wst.xml.xpath2.processor.internal.types.QName;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSString;

/**
 * The prefixes used by the XQuery Formal Semantics are not reserved: the W3C
 * test suite only binds fs.
 */
public class PrefixTest extends AbstractPsychoPathTest {

	private static final String NAMESPACE = "http://www.example.com/";

	public void testOpPrefix() throws Exception {
		assertEquals(NAMESPACE + "op", namespaceOf("op"));
	}

	public void testDmPrefix() throws Exception {
		assertEquals(NAMESPACE + "dm", namespaceOf("dm"));
	}

	public void testFsVariable() throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		dc.add_namespace("fs", NAMESPACE + "fs");
		QName name = new QName("fs", "dot", NAMESPACE + "fs");
		dc.add_variable(name);
		dc.set_variable(name, new XSString("value"));
		assertEquals("value", evaluate(dc, "$fs:dot"));
	}

	private String namespaceOf(String prefix) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		dc.add_namespace(prefix, NAMESPACE + prefix);
		return evaluate(dc, "fn:namespace-uri-from-QName(xs:QName('" + prefix + ":x'))");
	}

	private String evaluate(DynamicContext dc, String xpath) throws Exception {
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
