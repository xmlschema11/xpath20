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
 * The predicates of a reverse step count the positions from the nearest node
 * to the context node, and the result is in document order. The W3C test suite
 * has no XPath case for this.
 */
public class ReverseStepTest extends AbstractPsychoPathTest {

	public void testPositions() throws Exception {
		assertEquals("works", evaluate("name(/works/employee[12]/overtime/ancestor::*[last()])"));
		assertEquals("true", evaluate("/works/employee[3]/preceding-sibling::employee[position() = 1] is /works/employee[2]"));
	}

	public void testDocumentOrder() throws Exception {
		assertEquals("works employee", evaluate("/works/employee[12]/overtime/string-join(for $a in ancestor::*[position() le 2] return name($a), ' ')"));
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/works-mod.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
