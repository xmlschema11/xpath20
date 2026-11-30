
/*******************************************************************************
 * Copyright (c) 2009 Standards for Technology in Automotive Retail and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 * 
 * Contributors:
 *     David Carver - STAR - initial api and implementation bug 262765
 *     Jesper S Moller - bug 283214 - fix IF THEN ELSE parsing and update grammars 
 *******************************************************************************/
package org.eclipse.wst.xml.xpath2.processor.testsuite.core;

import java.net.URL;

import org.apache.xerces.xs.XSModel;
import org.eclipse.wst.xml.xpath2.processor.*;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;
import org.eclipse.wst.xml.xpath2.processor.test.AbstractPsychoPathTest;
      
      
public class CondExprTest extends AbstractPsychoPathTest {

   //Adapted from example in spec; test expression is a relational expression.
   public void test_CondExpr012() throws Exception {
      String inputFile = "/TestSources/xq311A.xml";
      String xqFile = "/Queries/XQuery/Expressions/CondExpr/CondExpr012.xq";
      String resultFile = "/ExpectedTestResults/Expressions/CondExpr/CondExpr012.xml";
      String expectedResult = getExpectedResult(resultFile);
      URL fileURL = bundle.getEntry(inputFile);
      loadDOMDocument(fileURL);
      
      // Get XML Schema Information for the Document
      XSModel schema = getGrammar();

      DynamicContext dc = setupDynamicContext(schema);

      String xpath = extractXPathExpression(xqFile, inputFile, "out");
      String actual = null;
      try {
	   	  XPath path = compileXPath(dc, xpath);
	
	      Evaluator eval = new DefaultEvaluator(dc, domDoc);
	      ResultSequence rs = eval.evaluate(path);
         
          actual = buildXMLResultString(rs);
	
      } catch (XPathParserException ex) {
    	 actual = ex.code();
      } catch (StaticError ex) {
         actual = ex.code();
      } catch (DynamicError ex) {
         actual = ex.code();
      }

      // trim the expected result to only contain the attribute name:
      // <out name="axolotl"/>  -> axolotl
      expectedResult = trimSurrounding(expectedResult, "<out name=\"", "\"/>");

      assertEquals("XPath Result Error " + xqFile + ":", expectedResult, actual);
   }

}
      