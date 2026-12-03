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

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.dom.DOMResult;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.apache.xerces.dom.PSVIDocumentImpl;
import org.eclipse.wst.xml.xpath2.processor.DefaultDynamicContext;
import org.eclipse.wst.xml.xpath2.processor.DefaultEvaluator;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

/**
 * The namespace of a QName value of a validated node comes from the
 * namespaces of the document, not from the ones of the XPath expression.
 */
public class SchemaQNameValueTest extends AbstractPsychoPathTest {

	private static final String TYPES
			= "<xs:simpleType name='list'><xs:list itemType='xs:QName'/></xs:simpleType>"
			+ "<xs:simpleType name='union'><xs:union memberTypes='xs:integer xs:QName'/></xs:simpleType>"
			+ "<xs:simpleType name='nested'><xs:union memberTypes='xs:boolean union'/></xs:simpleType>"
			+ "<xs:simpleType name='unions'><xs:list itemType='union'/></xs:simpleType>";

	private static final String SCHEMA
			= "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>"
			+ TYPES
			+ "<xs:element name='root'><xs:complexType>"
			+ "<xs:sequence>"
			+ "<xs:element name='q' type='xs:QName'/>"
			+ "<xs:element name='l' type='list'/>"
			+ "<xs:element name='u' type='union'/>"
			+ "<xs:element name='n' type='nested'/>"
			+ "<xs:element name='m' type='unions'/>"
			+ "<xs:element name='c'><xs:complexType><xs:simpleContent><xs:extension base='union'/></xs:simpleContent></xs:complexType></xs:element>"
			+ "</xs:sequence>"
			+ "<xs:attribute name='q' type='xs:QName'/>"
			+ "<xs:attribute name='l' type='list'/>"
			+ "<xs:attribute name='u' type='union'/>"
			+ "<xs:attribute name='n' type='nested'/>"
			+ "<xs:attribute name='m' type='unions'/>"
			+ "<xs:attribute name='x' type='xs:QName'/>"
			+ "</xs:complexType></xs:element>"
			+ "</xs:schema>";

	// the prefix "a" is bound to another namespace in the XPath expressions, where "b" is the one bound to "urn:a"
	private static final String DOCUMENT
			= "<root xmlns:a='urn:a' q='a:x' l='a:x a:y' u='a:x' n='a:x' m='1 a:x' x='x'>"
			+ "<q>a:x</q><l>a:x a:y</l><u>a:x</u><n>a:x</n><m>1 a:x</m><c>a:x</c>"
			+ "</root>";

	@Override
	protected void setUp() throws Exception {
		super.setUp();
		Schema schema = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(new StreamSource(new StringReader(SCHEMA)));
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		Document source = factory.newDocumentBuilder().parse(new InputSource(new StringReader(DOCUMENT)));
		PSVIDocumentImpl validated = new PSVIDocumentImpl();
		schema.newValidator().validate(new DOMSource(source), new DOMResult(validated));
		domDoc = validated;
	}

	public void testAttributes() throws Exception {
		assertEquals("urn:a", evaluate("namespace-uri-from-QName(data(/root/@q))", null));
		assertEquals("true", evaluate("/root/@q eq xs:QName('b:x')", null));
		assertEquals("false", evaluate("/root/@q eq xs:QName('a:x')", null));
		assertEquals("true", evaluate("every $n in data(/root/@l) satisfies namespace-uri-from-QName($n) eq 'urn:a'", null));
		assertEquals("true", evaluate("/root/@u eq xs:QName('b:x')", null));
		assertEquals("true", evaluate("/root/@n eq xs:QName('b:x')", null));
		assertEquals("true", evaluate("data(/root/@m)[2] eq xs:QName('b:x')", null));
	}

	public void testElements() throws Exception {
		assertEquals("urn:a", evaluate("namespace-uri-from-QName(data(/root/q))", null));
		assertEquals("true", evaluate("/root/q eq xs:QName('b:x')", null));
		assertEquals("false", evaluate("/root/q eq xs:QName('a:x')", null));
		assertEquals("true", evaluate("every $n in data(/root/l) satisfies namespace-uri-from-QName($n) eq 'urn:a'", null));
		assertEquals("true", evaluate("/root/u eq xs:QName('b:x')", null));
		assertEquals("true", evaluate("/root/n eq xs:QName('b:x')", null));
		assertEquals("true", evaluate("data(/root/m)[2] eq xs:QName('b:x')", null));
		assertEquals("true", evaluate("/root/c eq xs:QName('b:x')", null));
	}

	// the document has no default namespace, the XPath expression has one
	public void testNoNamespace() throws Exception {
		assertEquals("", evaluate("namespace-uri-from-QName(data(/*/@x))", "urn:default"));
	}

	private String evaluate(String xpath, String defaultNamespace) throws Exception {
		DefaultDynamicContext dc = setupDynamicContext(null);
		dc.add_namespace("a", "urn:other");
		dc.add_namespace("b", "urn:a");
		if (defaultNamespace != null) {
			addXPathDefaultNamespace(defaultNamespace);
		}
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
