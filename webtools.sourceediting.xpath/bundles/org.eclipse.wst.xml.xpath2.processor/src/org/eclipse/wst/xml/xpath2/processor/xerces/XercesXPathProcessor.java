/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.xerces;

import java.lang.ref.SoftReference;
import java.net.URI;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import javax.xml.namespace.NamespaceContext;

import org.apache.xerces.xs.XSElementDeclaration;
import org.apache.xerces.xs.XSModel;
import org.apache.xerces.xs.XSNamespaceItemList;
import org.apache.xerces.xs.XSObjectList;
import org.apache.xerces.xs.xpath.XPathAtomicValue;
import org.apache.xerces.xs.xpath.XPathDynamicContext;
import org.apache.xerces.xs.xpath.XPathException;
import org.apache.xerces.xs.xpath.XPathExpression;
import org.apache.xerces.xs.xpath.XPathProcessor;
import org.apache.xerces.xs.xpath.XPathStaticContext;
import org.eclipse.wst.xml.xpath2.processor.DefaultDynamicContext;
import org.eclipse.wst.xml.xpath2.processor.DefaultEvaluator;
import org.eclipse.wst.xml.xpath2.processor.DynamicError;
import org.eclipse.wst.xml.xpath2.processor.Evaluator;
import org.eclipse.wst.xml.xpath2.processor.JFlexCupParser;
import org.eclipse.wst.xml.xpath2.processor.ResultSequence;
import org.eclipse.wst.xml.xpath2.processor.ResultSequenceFactory;
import org.eclipse.wst.xml.xpath2.processor.StaticError;
import org.eclipse.wst.xml.xpath2.processor.StaticNameResolver;
import org.eclipse.wst.xml.xpath2.processor.XPath20TypeHelper;
import org.eclipse.wst.xml.xpath2.processor.XPathParserException;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;
import org.eclipse.wst.xml.xpath2.processor.function.FnFunctionLibrary;
import org.eclipse.wst.xml.xpath2.processor.function.XSCtrLibrary;
import org.eclipse.wst.xml.xpath2.processor.internal.Focus;
import org.eclipse.wst.xml.xpath2.processor.internal.XPathCupRestricted;
import org.eclipse.wst.xml.xpath2.processor.internal.types.AnyType;
import org.eclipse.wst.xml.xpath2.processor.internal.types.ElementType;
import org.eclipse.wst.xml.xpath2.processor.internal.types.QName;
import org.eclipse.wst.xml.xpath2.processor.internal.types.SchemaTypeValueFactory;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSBoolean;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Lets Xerces evaluate with this processor the XPath expressions of the XML
 * Schema 1.1 schemas (assertions and type alternatives): Xerces finds this
 * class with <code>java.util.ServiceLoader</code>.
 */
public final class XercesXPathProcessor implements XPathProcessor {

	public String getXPathVersion() {
		return "2.0";
	}

	public XPathExpression compile(String expression, XPathStaticContext context) throws XPathException {
		XPath xpath;
		try {
			// the inner parentheses: the expression can be a sequence, like "a, b"
			xpath = new JFlexCupParser().parse("boolean((" + expression + "))", true);
			if (!context.isValueDeclared()) {
				// the names of the assertions have always been checked at evaluation time only
				new StaticNameResolver(new Context(context, null)).check(xpath);
			}
		}
		catch (XPathParserException ex) {
			boolean isRootless = XPathCupRestricted.ROOT_ACCESS.equals(ex.getMessage());
			throw new XPathException(isRootless ? XPathException.NO_DOCUMENT_NODE : XPathParserException.INVALID_XPATH_EXPRESSION,
									 ex.getMessage(), ex);
		}
		catch (StaticError ex) {
			throw new XPathException(ex.code(), ex.getMessage(), ex);
		}
		return new Expression(xpath, context);
	}

	private static ResultSequence newSequence(List<XPathAtomicValue> values) throws XPathException {
		ResultSequence sequence = ResultSequenceFactory.create_new();
		for (Iterator<XPathAtomicValue> iter = values.iterator(); iter.hasNext(); ) {
			XPathAtomicValue value = iter.next();
			AnyType item;
			try {
				item = SchemaTypeValueFactory.newSchemaTypeValue(XPath20TypeHelper.getXSDTypeShortCode(value.getTypeDefinition()),
																 value.getLexicalValue());
			}
			catch (RuntimeException ex) {
				item = null;
			}
			if (item == null) {
				throw new XPathException("FORG0001", "'" + value.getLexicalValue() + "' is not a valid value of its type");
			}
			NamespaceContext namespaceContext = value.getNamespaceContext();
			if (item instanceof QName && namespaceContext != null) {
				// otherwise the engine would resolve the prefix with the namespaces of the expression
				QName qName = (QName) item;
				String uri = namespaceContext.getNamespaceURI(qName.prefix() != null ? qName.prefix() : "");
				qName.set_namespace("".equals(uri) ? null : uri);
			}
			sequence.add(item);
		}
		return sequence;
	}

	private static final class Expression implements XPathExpression {

		private final XPath fXPath;
		private final XPathStaticContext fStaticContext;

		// creating a context of the engine takes far longer than an evaluation
		private final AtomicReference<SoftReference<Context>> fIdleContext = new AtomicReference<SoftReference<Context>>();

		Expression(XPath xpath, XPathStaticContext staticContext) {
			fXPath = xpath;
			fStaticContext = staticContext;
		}

		public boolean evaluate(XPathDynamicContext context) throws XPathException {
			Element contextNode = context.getContextNode();
			Document document = contextNode != null ? contextNode.getOwnerDocument() : null;
			SoftReference<Context> idleContext = fIdleContext.getAndSet(null);
			Context dynamicContext = idleContext != null ? idleContext.get() : null;
			if (dynamicContext == null || !dynamicContext.setSchema(context.getSchema())) {
				dynamicContext = new Context(fStaticContext, context.getSchema());
			}
			if (fStaticContext.isValueDeclared()) {
				dynamicContext.set_variable(new QName("value"), newSequence(context.getValue()));
			}
			try {
				new StaticNameResolver(dynamicContext).check(fXPath);
				Evaluator evaluator;
				if (contextNode != null) {
					// the root node of the XDM tree is the root element of the document
					evaluator = new DefaultEvaluator(dynamicContext, document, document.getDocumentElement());
					ResultSequence focus = ResultSequenceFactory.create_new();
					focus.add(new ElementType(contextNode));
					dynamicContext.set_focus(new Focus(focus));
				}
				else {
					evaluator = new DefaultEvaluator(dynamicContext, null);
				}
				ResultSequence result = evaluator.evaluate(fXPath);
				// after an error the scopes of its variables may be wrong
				if (dynamicContext.release()) {
					fIdleContext.set(dynamicContext.fReference);
				}
				return result != null && result.size() == 1 && result.get(0) instanceof XSBoolean
					   && ((XSBoolean) result.get(0)).value();
			}
			catch (StaticError ex) {
				throw new XPathException(ex.code(), ex.getMessage(), ex);
			}
			catch (DynamicError ex) {
				throw new XPathException(ex.code(), ex.getMessage(), ex);
			}
		}

	}

	private static final class Context extends DefaultDynamicContext {

		// the model of a schema that's no longer used can be big
		final SoftReference<Context> fReference = new SoftReference<Context>(this);

		private XSModel fSchema;

		// the engine keeps what the next evaluation must not see
		private boolean fIsStateful;

		Context(XPathStaticContext staticContext, XSModel schema) {
			super(schema, null);
			fSchema = schema;
			for (Iterator<Map.Entry<String, String>> iter = staticContext.getNamespaces().entrySet().iterator(); iter.hasNext(); ) {
				Map.Entry<String, String> namespace = iter.next();
				add_namespace(namespace.getKey(), namespace.getValue());
			}
			if (staticContext.getDefaultElementNamespace() != null) {
				add_namespace(null, staticContext.getDefaultElementNamespace());
			}
			if (staticContext.getBaseURI() != null) {
				set_base_uri(staticContext.getBaseURI());
			}
			add_function_library(new FnFunctionLibrary());
			add_function_library(new XSCtrLibrary());
		}

		public GregorianCalendar current_date_time() {
			fIsStateful = true;
			return super.current_date_time();
		}

		public ResultSequence get_doc(URI resolved) {
			fIsStateful = true;
			return super.get_doc(resolved);
		}

		public XSObjectList substitution_group(XSElementDeclaration head) {
			// the only part of a model that the engine doesn't read from its grammars
			return fSchema.getSubstitutionGroup(head);
		}

		/*
		 * False if the model doesn't have the grammars of the model of this context:
		 * the validator creates a model for every element with assertions.
		 */
		boolean setSchema(XSModel schema) {
			if (schema != fSchema) {
				if (schema == null || fSchema == null) {
					return false;
				}
				XSNamespaceItemList grammars = schema.getNamespaceItems();
				XSNamespaceItemList ownGrammars = fSchema.getNamespaceItems();
				if (grammars.getLength() != ownGrammars.getLength()) {
					return false;
				}
				for (int idx = grammars.getLength() - 1; idx >= 0; idx--) {
					if (grammars.item(idx) != ownGrammars.item(idx)) {
						return false;
					}
				}
				fSchema = schema;
			}
			return true;
		}

		/*
		 * Forgets the evaluated document: false if this context can't be used again.
		 */
		boolean release() {
			if (fIsStateful) {
				return false;
			}
			set_focus(null);
			setRootNode(null);
			return true;
		}

	}

}
