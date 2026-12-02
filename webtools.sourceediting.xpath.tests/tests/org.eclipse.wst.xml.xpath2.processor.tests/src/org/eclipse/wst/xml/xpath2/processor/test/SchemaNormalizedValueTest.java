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
import org.eclipse.wst.xml.xpath2.processor.DefaultEvaluator;
import org.eclipse.wst.xml.xpath2.processor.DynamicContext;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

/**
 * A validator can leave in the document the whitespace that the schema
 * ignores: the values normalized by the schema are in the PSVI.
 */
public class SchemaNormalizedValueTest extends AbstractPsychoPathTest {

	private static final String TYPES
			= "<xs:simpleType name='list'><xs:list itemType='xs:integer'/></xs:simpleType>"
			+ "<xs:simpleType name='union'><xs:union memberTypes='xs:integer xs:boolean'/></xs:simpleType>";

	private static final String SCHEMA
			= "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>"
			+ TYPES
			+ "<xs:element name='root'><xs:complexType>"
			+ "<xs:sequence>"
			+ "<xs:element name='i' type='xs:integer'/>"
			+ "<xs:element name='b' type='xs:boolean'/>"
			+ "<xs:element name='k' type='xs:token'/>"
			+ "<xs:element name='s' type='xs:string'/>"
			+ "<xs:element name='l' type='list'/>"
			+ "<xs:element name='u' type='union'/>"
			+ "<xs:element name='c'><xs:complexType><xs:simpleContent><xs:extension base='xs:integer'/></xs:simpleContent></xs:complexType></xs:element>"
			+ "<xs:element name='m'><xs:complexType mixed='true'><xs:sequence><xs:element name='e' type='xs:string'/></xs:sequence></xs:complexType></xs:element>"
			+ "</xs:sequence>"
			+ "<xs:attribute name='i' type='xs:integer'/>"
			+ "<xs:attribute name='b' type='xs:boolean'/>"
			+ "<xs:attribute name='k' type='xs:token'/>"
			+ "<xs:attribute name='s' type='xs:string'/>"
			+ "<xs:attribute name='l' type='list'/>"
			+ "<xs:attribute name='u' type='union'/>"
			+ "</xs:complexType></xs:element>"
			+ "</xs:schema>";

	private static final String DOCUMENT
			= "<root i=' 1 ' b=' true ' k='  a   b  ' s='  a   b  ' l='  1   2  ' u=' 1 '>"
			+ "<i> 1 </i><b> true </b><k>  a   b  </k><s>  a   b  </s><l>  1   2  </l><u> 1 </u><c> 2 </c><m> x <e> y </e> z </m>"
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
		assertEquals("true", evaluate("/root/@i = 1"));
		assertEquals("true", evaluate("/root/@b = true()"));
		assertEquals("true", evaluate("/root/@k = 'a b'"));
		assertEquals("3", evaluate("string-length(/root/@k)"));
		assertEquals("1 2", evaluate("data(/root/@l)"));
		assertEquals("true", evaluate("/root/@u = 1"));
	}

	public void testElements() throws Exception {
		assertEquals("true", evaluate("/root/i = 1"));
		assertEquals("true", evaluate("/root/b = true()"));
		assertEquals("true", evaluate("/root/k = 'a b'"));
		assertEquals("3", evaluate("string-length(/root/k)"));
		assertEquals("1 2", evaluate("data(/root/l)"));
		assertEquals("true", evaluate("/root/u = 1"));
		assertEquals("true", evaluate("/root/c = 2"));
	}

	// xs:string keeps the whitespace, and so does mixed content
	public void testOtherValues() throws Exception {
		assertEquals("9", evaluate("string-length(/root/@s)"));
		assertEquals("9", evaluate("string-length(/root/s)"));
		assertEquals("9", evaluate("string-length(/root/m)"));
	}

	private String evaluate(String xpath) throws Exception {
		DynamicContext dc = setupDynamicContext(null);
		XPath path = compileXPath(dc, xpath);
		return buildResultString(new DefaultEvaluator(dc, domDoc).evaluate(path));
	}
}
