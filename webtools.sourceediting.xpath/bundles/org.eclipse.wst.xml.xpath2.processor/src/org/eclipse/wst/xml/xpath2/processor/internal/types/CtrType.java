/*******************************************************************************
 * Copyright (c) 2005, 2009 Andrea Bittau, University College London, and others
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 *     Andrea Bittau - initial API and implementation from the PsychoPath XPath 2.0 
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.internal.types;

import java.util.regex.Pattern;

import org.eclipse.wst.xml.xpath2.processor.DynamicError;
import org.eclipse.wst.xml.xpath2.processor.ResultSequence;
import org.eclipse.wst.xml.xpath2.processor.ResultSequenceFactory;

/**
 * A representation of the CtrType datatype
 */
public abstract class CtrType extends AnyAtomicType {
	private static final Pattern EDGE_SPACES = Pattern.compile("^[ \t\r\n]+|[ \t\r\n]+$");
	private static final Pattern SPACES = Pattern.compile("[ \t\r\n]+");

	// used for constructor functions
	// arg is either empty sequence, or 1 anyatomictype
	/**
	 * Used for constructor function.
	 * 
	 * @param arg
	 *            Either an empty sequence or 1 atomic type
	 * @return The resulting ResultSequence
	 */
	public abstract ResultSequence constructor(ResultSequence arg)
			throws DynamicError;

	/**
	 * Retrieves the datatype's name
	 * 
	 * @return String representation of the datatype's name
	 */
	public abstract String type_name();

	/**
	 * Casts the argument to this type, after applying the whitespace facet of
	 * this type to a string or an untyped value.
	 * 
	 * @param arg
	 *            Either an empty sequence or 1 atomic type
	 * @return The resulting ResultSequence
	 */
	public ResultSequence cast(ResultSequence arg) throws DynamicError {
		if (!arg.empty()) {
			AnyType item = arg.first();
			// a QName can be cast only to the string types, xs:untypedAtomic and xs:QName
			if (item instanceof QName && !(this instanceof XSString || this instanceof XSUntypedAtomic || this instanceof QName))
				throw DynamicError.invalidType();
			if (item instanceof XSString || item instanceof XSUntypedAtomic) {
				String value = item.string_value();
				String normalized = white_space(value);
				if (!normalized.equals(value)) {
					item = item instanceof XSUntypedAtomic ? (AnyType) new XSUntypedAtomic(normalized) : new XSString(normalized);
					arg = ResultSequenceFactory.create_new(item);
				}
			}
		}
		return constructor(arg);
	}

	/**
	 * Applies the whitespace facet of this type: it is collapse for all the
	 * types but the ones derived from xs:string.
	 */
	protected String white_space(String value) {
		return collapse(value);
	}

	protected static String collapse(String value) {
		return SPACES.matcher(EDGE_SPACES.matcher(value).replaceAll("")).replaceAll(" ");
	}
}
