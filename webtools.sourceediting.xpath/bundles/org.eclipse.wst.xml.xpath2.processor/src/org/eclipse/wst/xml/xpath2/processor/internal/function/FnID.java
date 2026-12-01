/*******************************************************************************
 * Copyright (c) 2009, 2010 Standard for Technology in Automotive Retail, and others
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 * 	   David Carver (STAR) - bug 281168 - initial API and implementation
 *     David Carver  - bug 281186 - implementation of fn:id and fn:idref
 *     Mukul Gandhi - bug 280798 - PsychoPath XPath 2.0 support for JDK 1.4
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.internal.function;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.StringTokenizer;

import javax.xml.XMLConstants;

import org.eclipse.wst.xml.xpath2.processor.DynamicContext;
import org.eclipse.wst.xml.xpath2.processor.DynamicError;
import org.eclipse.wst.xml.xpath2.processor.ResultSequence;
import org.eclipse.wst.xml.xpath2.processor.ResultSequenceFactory;
import org.eclipse.wst.xml.xpath2.processor.internal.SeqType;
import org.eclipse.wst.xml.xpath2.processor.internal.TypeError;
import org.eclipse.wst.xml.xpath2.processor.internal.types.AnyType;
import org.eclipse.wst.xml.xpath2.processor.internal.types.AttrType;
import org.eclipse.wst.xml.xpath2.processor.internal.types.ElementType;
import org.eclipse.wst.xml.xpath2.processor.internal.types.NodeType;
import org.eclipse.wst.xml.xpath2.processor.internal.types.QName;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSString;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

/**
 * Returns the sequence of element nodes that have an ID value matching the value of one
 * or more of the IDREF values supplied in $arg .
 */
public class FnID extends Function {
	private static Collection _expected_args = null;
	
	/**
	 * Constructor for FnInsertBefore.
	 */
	public FnID() {
		super(new QName("id"), 1, 2);
	}

	/**
	 * Evaluate arguments.
	 * 
	 * @param args
	 *            argument expressions.
	 * @throws DynamicError
	 *             Dynamic error.
	 * @return Result of evaluation.
	 */
	public ResultSequence evaluate(Collection args) throws DynamicError {
		return id(args, dynamic_context());
	}

	/**
	 * Insert-Before operation.
	 * 
	 * @param args
	 *            Result from the expressions evaluation.
	 * @throws DynamicError
	 *             Dynamic error.
	 * @return Result of fn:insert-before operation.
	 */
	public static ResultSequence id(Collection args, DynamicContext context) throws DynamicError {
		Collection cargs = Function.convert_arguments(args, expected_args());

		Iterator argIt = cargs.iterator();
		ResultSequence idrefRS = (ResultSequence) argIt.next();
		Set ids = new HashSet();
		for (Iterator i = idrefRS.iterator(); i.hasNext();) {
			StringTokenizer tokens = new StringTokenizer(((AnyType) i.next()).string_value());
			while (tokens.hasMoreTokens())
				ids.add(tokens.nextToken());
		}
		Document document = document(argIt.hasNext() ? (ResultSequence) argIt.next() : null, context);

		ResultSequence rs = ResultSequenceFactory.create_new();
		if (!ids.isEmpty() && document.getDocumentElement() != null)
			find(document.getDocumentElement(), ids, rs);
		return rs;
	}

	/**
	 * Returns the document to search: the root of the node argument, or of
	 * the context item when the argument is missing.
	 */
	static Document document(ResultSequence nodeArg, DynamicContext context) throws DynamicError {
		AnyType item;
		if (nodeArg == null) {
			item = context.context_item();
			if (item == null)
				throw DynamicError.contextUndefined();
			if (!(item instanceof NodeType))
				throw new DynamicError(TypeError.invalid_type(null));
		} else
			item = nodeArg.first();

		Node node = ((NodeType) item).node_value();
		while (true) {
			Node parent = node.getNodeType() == Node.ATTRIBUTE_NODE ? ((Attr) node).getOwnerElement() : node.getParentNode();
			if (parent == null)
				break;
			node = parent;
		}
		if (node.getNodeType() != Node.DOCUMENT_NODE)
			throw DynamicError.noContextDoc();
		return (Document) node;
	}

	// an ID selects only the first element that has it, in document order
	private static void find(Element element, Set ids, ResultSequence rs) {
		boolean found = new ElementType(element).isID() && ids.remove(element.getTextContent().trim());
		NamedNodeMap attributes = element.getAttributes();
		for (int i = 0; i < attributes.getLength(); i++) {
			Attr attribute = (Attr) attributes.item(i);
			if (isID(attribute) && ids.remove(attribute.getValue().trim()))
				found = true;
		}
		if (found)
			rs.add(new ElementType(element));

		for (Node child = element.getFirstChild(); child != null && !ids.isEmpty(); child = child.getNextSibling()) {
			if (child.getNodeType() == Node.ELEMENT_NODE)
				find((Element) child, ids, rs);
		}
	}

	private static boolean isID(Attr attribute) {
		return new AttrType(attribute).isID()
				|| XMLConstants.XML_NS_URI.equals(attribute.getNamespaceURI()) && "id".equals(attribute.getLocalName());
	}

	/**
	 * Obtain a list of expected arguments.
	 * 
	 * @return Result of operation.
	 */
	public synchronized static Collection expected_args() {
		if (_expected_args == null) {
			_expected_args = new ArrayList();
			SeqType arg = new SeqType(new XSString(), SeqType.OCC_STAR);
			_expected_args.add(arg);
			_expected_args.add(new SeqType(SeqType.OCC_NONE));
		}

		return _expected_args;
	}
	
}
