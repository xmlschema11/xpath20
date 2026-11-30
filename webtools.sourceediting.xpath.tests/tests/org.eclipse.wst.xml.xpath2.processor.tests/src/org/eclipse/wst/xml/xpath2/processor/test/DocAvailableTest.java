/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.test;

import java.net.URL;

import org.eclipse.wst.xml.xpath2.processor.DefaultEvaluator;
import org.eclipse.wst.xml.xpath2.processor.DynamicContext;
import org.eclipse.wst.xml.xpath2.processor.DynamicError;
import org.eclipse.wst.xml.xpath2.processor.Evaluator;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;

/**
 * The W3C test suite only has error cases for fn:doc-available.
 */
public class DocAvailableTest extends AbstractPsychoPathTest {

	private static final String DOCUMENT = "/TestSources/emptydoc.xml";

	public void testAvailableDocument() throws Exception {
		assertEquals("true", docAvailable("'" + bundle.getEntry(DOCUMENT) + "'"));
	}

	public void testMissingDocument() throws Exception {
		assertEquals("false", docAvailable("'" + bundle.getEntry(DOCUMENT) + ".missing'"));
	}

	public void testEmptySequence() throws Exception {
		assertEquals("false", docAvailable("()"));
	}

	public void testInvalidURI() throws Exception {
		assertEquals("FODC0005", docAvailable("'%gg'"));
	}

	private String docAvailable(String argument) throws Exception {
		URL fileURL = bundle.getEntry(DOCUMENT);
		loadDOMDocument(fileURL);
		DynamicContext dc = setupDynamicContext(getGrammar());
		XPath path = compileXPath(dc, "fn:doc-available(" + argument + ")");
		Evaluator eval = new DefaultEvaluator(dc, domDoc);
		try {
			return buildResultString(eval.evaluate(path));
		} catch (DynamicError ex) {
			return ex.code();
		}
	}
}
