/*******************************************************************************
 * Copyright (c) 2009 Standards for Technology in Automotive Retail and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 * 
 * Contributors:
 *     David Carver - STAR - initial api and implementation bug 262765 
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.testsuite.functions;

import java.net.URL;

import org.apache.xerces.xs.XSModel;
import org.eclipse.wst.xml.xpath2.processor.*;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;
import org.eclipse.wst.xml.xpath2.processor.test.AbstractPsychoPathTest;

public class InScopePrefixesFuncTest extends AbstractPsychoPathTest {

	public void testInScopePrefixesRoot() throws Exception {
		// Test for the fix, for xpathDefaultNamespace
		String inputFile = "/TestSources/fsx_NS.xml";
		URL fileURL = bundle.getEntry(inputFile);
		loadDOMDocument(fileURL);

		// Get XML Schema Information for the Document
		XSModel schema = getGrammar();

		// set up XPath default namespace in Dynamic Context
		DynamicContext dc = setupDynamicContext(schema);
		dc.add_namespace("fsx", "http://www.example.com/filesystem");

		String xpath = "fn:in-scope-prefixes(./fsx:MyComputer)";
		XPath path = compileXPath(dc, xpath);

		Evaluator eval = new DefaultEvaluator(dc, domDoc);
		ResultSequence rs = eval.evaluate(path);
		
		String actual = buildResultString(rs);
		
		assertEquals("XPath Result Error: ", "fs", actual);

	}

	public void testInScopePrefixesChildNode() throws Exception {
		// Test for the fix, for xpathDefaultNamespace
		String inputFile = "/TestSources/fsx_NS.xml";
		URL fileURL = bundle.getEntry(inputFile);
		loadDOMDocument(fileURL);

		// Get XML Schema Information for the Document
		XSModel schema = getGrammar();

		// set up XPath default namespace in Dynamic Context
		DynamicContext dc = setupDynamicContext(schema);
		dc.add_namespace("fsx", "http://www.example.com/filesystem");

		String xpath = "fn:in-scope-prefixes(./fsx:MyComputer/fsx:Drive[1])";
		XPath path = compileXPath(dc, xpath);

		Evaluator eval = new DefaultEvaluator(dc, domDoc);
		ResultSequence rs = eval.evaluate(path);
		
		String actual = buildResultString(rs);
		
		assertEquals("XPath Result Error: ", "fs", actual);

	}
}
