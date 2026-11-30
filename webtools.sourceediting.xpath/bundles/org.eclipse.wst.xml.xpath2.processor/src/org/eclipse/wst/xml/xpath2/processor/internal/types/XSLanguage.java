/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.internal.types;

import java.util.regex.Pattern;

import org.eclipse.wst.xml.xpath2.processor.DynamicError;
import org.eclipse.wst.xml.xpath2.processor.ResultSequence;
import org.eclipse.wst.xml.xpath2.processor.ResultSequenceFactory;

/**
 * A representation of the language datatype
 */
public class XSLanguage extends XSToken {
	private static final String XS_LANGUAGE = "xs:language";

	private static final Pattern LANGUAGE = Pattern.compile("[a-zA-Z]{1,8}(-[a-zA-Z0-9]{1,8})*");

	/**
	 * Initialises using the supplied String
	 * 
	 * @param x
	 *            String to be stored
	 */
	public XSLanguage(String x) {
		super(x);
	}

	/**
	 * Initialises to null
	 */
	public XSLanguage() {
		this(null);
	}

	/**
	 * Retrieves the datatype's full pathname
	 * 
	 * @return "xs:language" which is the datatype's full pathname
	 */
	public String string_type() {
		return XS_LANGUAGE;
	}

	/**
	 * Retrieves the datatype's name
	 * 
	 * @return "language" which is the datatype's name
	 */
	public String type_name() {
		return "language";
	}

	/**
	 * Creates a new ResultSequence consisting of the extractable language
	 * within the supplied ResultSequence
	 * 
	 * @param arg
	 *            The ResultSequence from which to extract the language
	 * @return New ResultSequence consisting of the language supplied
	 * @throws DynamicError
	 *             FORG0001 if the value is not a valid language
	 */
	public ResultSequence constructor(ResultSequence arg) throws DynamicError {
		ResultSequence rs = ResultSequenceFactory.create_new();

		if (arg.empty())
			return rs;

		String value = arg.first().string_value();
		if (!LANGUAGE.matcher(value).matches()) {
			throw DynamicError.cant_cast(null);
		}

		rs.add(new XSLanguage(value));

		return rs;
	}
}
