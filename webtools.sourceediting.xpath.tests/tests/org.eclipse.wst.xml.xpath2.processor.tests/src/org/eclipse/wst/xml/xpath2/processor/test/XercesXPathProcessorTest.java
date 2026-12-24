/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.test;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;

import javax.xml.namespace.NamespaceContext;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.apache.xerces.impl.Constants;
import org.apache.xerces.impl.xs.SchemaGrammar;
import org.apache.xerces.jaxp.validation.XMLSchema11Factory;
import org.apache.xerces.xs.XSModel;
import org.apache.xerces.xs.XSSimpleTypeDefinition;
import org.apache.xerces.xs.xpath.XPathAtomicValue;
import org.apache.xerces.xs.xpath.XPathDynamicContext;
import org.apache.xerces.xs.xpath.XPathException;
import org.apache.xerces.xs.xpath.XPathExpression;
import org.apache.xerces.xs.xpath.XPathProcessor;
import org.apache.xerces.xs.xpath.XPathStaticContext;
import org.eclipse.wst.xml.xpath2.processor.xerces.XercesXPathProcessor;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;

import junit.framework.TestCase;

/**
 * The processor, as Xerces uses it for the XPath expressions of the XML Schema
 * 1.1 schemas.
 */
public class XercesXPathProcessorTest extends TestCase {

	private static final String XS = "http://www.w3.org/2001/XMLSchema";

	public void testXercesFindsIt() {
		Iterator<XPathProcessor> processors = ServiceLoader.load(XPathProcessor.class).iterator();
		assertTrue(processors.hasNext());
		assertEquals(XercesXPathProcessor.class, processors.next().getClass());
		assertFalse(processors.hasNext());
	}

	public void testVersion() {
		assertEquals("2.0", new XercesXPathProcessor().getXPathVersion());
	}

	public void testValue() throws Exception {
		XPathExpression expression = compile("$value gt 2 and $value instance of xs:integer", true);
		assertTrue(expression.evaluate(dynamicContext(null, "3", "integer")));
		assertFalse(expression.evaluate(dynamicContext(null, "2", "integer")));
		// the same expression, with the values of a list
		expression = compile("count($value) eq 2 and $value[2] eq xs:dayTimeDuration('PT2S')", true);
		assertTrue(expression.evaluate(dynamicContext(null, "PT1S PT2S", "dayTimeDuration")));
		assertFalse(expression.evaluate(dynamicContext(null, "PT1S", "dayTimeDuration")));
	}

	public void testContextNode() throws Exception {
		Element root = parse("<root xmlns='urn:test' kind='a'><item/><item/></root>");
		assertTrue(compile("count(t:item) eq 2 and @kind eq 'a'", false).evaluate(dynamicContext(root, null, null)));
		// the default namespace of the element names
		assertTrue(compile("count(item) eq 2", false, "urn:test").evaluate(dynamicContext(root, null, null)));
		assertFalse(compile("count(item) eq 2", false).evaluate(dynamicContext(root, null, null)));
		// the context node has no parent
		assertTrue(compile("empty(parent::node())", false).evaluate(dynamicContext(root, null, null)));
	}

	public void testSequence() throws Exception {
		assertTrue(compile("1, ()", false).evaluate(dynamicContext(null, null, null)));
	}

	public void testBaseURI() throws Exception {
		assertTrue(compile("static-base-uri() eq xs:anyURI('urn:test:schema.xsd')", false).evaluate(dynamicContext(null, null, null)));
	}

	public void testStaticErrors() throws Exception {
		assertEquals("XPST0003", compileError("1 +", false));
		assertEquals(XPathException.NO_DOCUMENT_NODE, compileError("/root", false));
		assertEquals("XPST0017", compileError("unknown()", false));
		assertEquals("XPST0081", compileError("u:item", false));
		// the names of the assertions are checked when they are evaluated
		XPathExpression expression = compile("unknown()", true);
		try {
			expression.evaluate(dynamicContext(null, "3", "integer"));
			fail();
		} catch (XPathException ex) {
			assertEquals("XPST0017", ex.getCode());
		}
	}

	public void testDynamicError() throws Exception {
		XPathExpression expression = compile("xs:integer($value) gt 2", true);
		try {
			expression.evaluate(dynamicContext(null, "abc", "string"));
			fail();
		} catch (XPathException ex) {
			assertEquals("FORG0001", ex.getCode());
		}
		// the expression still works after an error
		assertTrue(expression.evaluate(dynamicContext(null, "3", "string")));
	}

	public void testInvalidValue() throws Exception {
		XPathExpression expression = compile("true()", true);
		String[] types = { "integer", "date" };
		for (int idx = 0; idx < types.length; idx++) {
			try {
				expression.evaluate(dynamicContext(null, "abc", types[idx]));
				fail(types[idx]);
			} catch (XPathException ex) {
				assertEquals("FORG0001", ex.getCode());
			}
		}
		assertTrue(expression.evaluate(dynamicContext(null, "3", "integer")));
	}

	public void testValidation() throws Exception {
		SchemaFactory factory = new XMLSchema11Factory();
		factory.setFeature("http://apache.org/xml/features/validation/cta-full-xpath-checking", true);
		Schema schema = factory.newSchema(new StreamSource(new StringReader(
				"<xs:schema xmlns:xs='" + XS + "'>"
				+ "<xs:element name='root'><xs:complexType><xs:sequence>"
				+ "<xs:element name='item' maxOccurs='unbounded'>"
				+ "<xs:alternative test=\"starts-with(@kind, 'n')\" type='number'/>"
				+ "<xs:alternative type='text'/>"
				+ "</xs:element>"
				+ "</xs:sequence><xs:assert test='count(item) ge 2'/></xs:complexType></xs:element>"
				+ "<xs:complexType name='number'><xs:simpleContent><xs:extension base='positive'>"
				+ "<xs:attribute name='kind'/></xs:extension></xs:simpleContent></xs:complexType>"
				+ "<xs:complexType name='text'><xs:simpleContent><xs:extension base='xs:string'>"
				+ "<xs:attribute name='kind'/></xs:extension></xs:simpleContent></xs:complexType>"
				+ "<xs:simpleType name='positive'><xs:restriction base='xs:integer'>"
				+ "<xs:assertion test='$value gt 0'/></xs:restriction></xs:simpleType>"
				+ "</xs:schema>")));
		assertEquals(Collections.emptyList(),
				validate(schema, "<root><item kind='n1'>3</item><item kind='t'>x</item></root>"));
		assertEquals(Arrays.asList(new String[] { "cvc-assertion" }), validate(schema, "<root><item kind='t'>x</item></root>"));
		assertEquals(Arrays.asList(new String[] { "cvc-assertions-valid", "cvc-assertion" }),
				validate(schema, "<root><item kind='n1'>-3</item><item kind='t'>x</item></root>"));
		assertEquals(Arrays.asList(new String[] { "cvc-datatype-valid.1.2.1", "cvc-complex-type.2.2" }),
				validate(schema, "<root><item kind='n1'>x</item><item kind='t'>x</item></root>").subList(0, 2));
	}

	private static List<String> validate(Schema schema, String document) throws Exception {
		final List<String> errors = new ArrayList<String>();
		Validator validator = schema.newValidator();
		validator.setErrorHandler(new ErrorHandler() {
			public void warning(SAXParseException exception) {
			}

			public void error(SAXParseException exception) {
				String message = exception.getMessage();
				errors.add(message.substring(0, message.indexOf(':')));
			}

			public void fatalError(SAXParseException exception) throws SAXParseException {
				throw exception;
			}
		});
		validator.validate(new StreamSource(new StringReader(document)));
		return errors;
	}

	private static Element parse(String document) throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		Document result = factory.newDocumentBuilder().parse(new InputSource(new StringReader(document)));
		return result.getDocumentElement();
	}

	private static XPathExpression compile(String expression, boolean isValueDeclared) throws XPathException {
		return compile(expression, isValueDeclared, null);
	}

	private static XPathExpression compile(String expression, final boolean isValueDeclared, final String defaultElementNamespace)
			throws XPathException {
		final Map<String, String> namespaces = new HashMap<String, String>();
		namespaces.put("xs", XS);
		namespaces.put("t", "urn:test");
		return new XercesXPathProcessor().compile(expression, new XPathStaticContext() {
			public Map<String, String> getNamespaces() {
				return namespaces;
			}

			public String getDefaultElementNamespace() {
				return defaultElementNamespace;
			}

			public String getBaseURI() {
				return "urn:test:schema.xsd";
			}

			public boolean isValueDeclared() {
				return isValueDeclared;
			}
		});
	}

	private static String compileError(String expression, boolean isValueDeclared) {
		try {
			compile(expression, isValueDeclared);
		} catch (XPathException ex) {
			return ex.getCode();
		}
		return null;
	}

	/*
	 * A dynamic context whose $value has the given items, separated by spaces, of a built-in type.
	 */
	private static XPathDynamicContext dynamicContext(final Element contextNode, String values, String typeName) {
		final List<XPathAtomicValue> items = new ArrayList<XPathAtomicValue>();
		if (values != null) {
			final XSSimpleTypeDefinition type = (XSSimpleTypeDefinition) SchemaGrammar.getS4SGrammar(Constants.SCHEMA_VERSION_1_1)
					.getTypeDefinition(typeName);
			String[] lexicalValues = values.split(" ");
			for (int idx = 0; idx < lexicalValues.length; idx++) {
				final String lexicalValue = lexicalValues[idx];
				items.add(new XPathAtomicValue() {
					public String getLexicalValue() {
						return lexicalValue;
					}

					public XSSimpleTypeDefinition getTypeDefinition() {
						return type;
					}

					public NamespaceContext getNamespaceContext() {
						return null;
					}
				});
			}
		}
		return new XPathDynamicContext() {
			public Element getContextNode() {
				return contextNode;
			}

			public XSModel getSchema() {
				return null;
			}

			public List<XPathAtomicValue> getValue() {
				return items;
			}
		};
	}

}
