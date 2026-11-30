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
 * fn:unordered may return the items in any order: keeping it gives the same
 * results at every run, as the W3C test suite expects in K-SeqUnorderedFunc-7.
 */
public class UnorderedTest extends AbstractPsychoPathTest {

	public void testOrderIsKept() throws Exception {
		assertEquals("true", evaluate("fn:deep-equal(fn:unordered(1 to 50), 1 to 50)"));
		assertEquals("3 a 1", evaluate("fn:unordered((3, 'a', 1))"));
	}

	public void testEmptySequence() throws Exception {
		assertEquals("true", evaluate("fn:empty(fn:unordered(()))"));
	}

	private String evaluate(String xpath) throws Exception {
		loadDOMDocument(bundle.getEntry("/TestSources/emptydoc.xml"));
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
