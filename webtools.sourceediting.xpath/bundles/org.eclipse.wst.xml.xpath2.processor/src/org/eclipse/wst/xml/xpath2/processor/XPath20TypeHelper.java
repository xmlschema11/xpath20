/*******************************************************************************
 * Copyright (c) 2010 Mukul Gandhi, and others
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 *     Mukul Gandhi - initial API and implementation
 *     Mukul Gandhi - bug 323900 - improving computing the typed value of element and attribute nodes, where the 
 *                                 schema type of nodes are simple, with varieties 'list' and 'union'.
 *     Mukul Gandhi - bug 343224 - allow user defined simpleType definitions to be available in in-scope schema types 
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor;

import org.apache.xerces.impl.Constants;
import org.apache.xerces.impl.dv.InvalidDatatypeValueException;
import org.apache.xerces.impl.dv.ValidatedInfo;
import org.apache.xerces.impl.dv.XSSimpleType;
import org.apache.xerces.impl.dv.xs.TypeValidatorHelper;
import org.apache.xerces.impl.validation.ValidationState;
import org.apache.xerces.xs.XSSimpleTypeDefinition;
import org.apache.xerces.xs.XSTypeDefinition;
import org.eclipse.wst.xml.xpath2.processor.function.XSCtrLibrary;

/**
 * An XPath 2.0 engine helper class, providing common method implementations for 
 * performing XML Schema evaluation tasks.  
 */
public class XPath20TypeHelper {

	/**
	 * Constructor for XPath20TypeHelper.
	 */
	public XPath20TypeHelper() {
	}
	
	// XPath engine specific constants to support new built-in types, 
	// introduced in XML Schema 1.1.
	/**
	 * The short code of the xs:dayTimeDuration type.
	 */
	public static short DAYTIMEDURATION_DT = -100;
	/**
	 * The short code of the xs:yearMonthDuration type.
	 */
	public static short YEARMONTHDURATION_DT = -101;
	/**
	 * The short code of the xs:dateTimeStamp type.
	 */
	public static short DATETIMESTAMP_DT = -102;
	
	
	/**
	 * Get Xerces "schema type" short code, given a type definition instance object. 
	 * Eclipse XPath 2.0 engine uses few custom type 'short codes', to support 
	 * XML Schema 1.1.
	 *
	 * @param typeDef
	 *            is the type definition.
	 * @return the short code of the type.
	 */
	public static short getXSDTypeShortCode(XSTypeDefinition typeDef) {
		
		// xsd type "short code" initializer
		short typeCode = -100;
		boolean xs11Types = false;
		
		String name = getBuiltInName(typeDef);
		if ("dayTimeDuration".equals(name)) {
			typeCode = DAYTIMEDURATION_DT;
			xs11Types = true;
		}
		else if ("yearMonthDuration".equals(name)) {
			typeCode = YEARMONTHDURATION_DT;
			xs11Types = true;
		}
		else if ("dateTimeStamp".equals(name)) {
			typeCode = DATETIMESTAMP_DT;
			xs11Types = true;
		}
		
		return (xs11Types ? typeCode : ((XSSimpleTypeDefinition) typeDef).getBuiltInKind());
		
	} // getXSDTypeShortCode

	// the name of the built-in type that a type is, or that it is derived from
	private static String getBuiltInName(XSTypeDefinition typeDef) {
		XSTypeDefinition type = typeDef;
		while (!XSCtrLibrary.XML_SCHEMA_NS.equals(type.getNamespace())) {
			XSTypeDefinition base = type.getBaseType();
			if (base == null || base == type) {
				return null;
			}
			type = base;
		}
		return type.getName();
	}
	
	
	/**
	 * Determine if a "string value" is valid for a given simpleType definition.
	 *
	 * @param value
	 *            is the string value.
	 * @param simplType
	 *            is the simpleType definition.
	 * @return true if the value is valid.
	 */
	public static boolean isValueValidForSimpleType(String value, XSSimpleType simplType) {
		
		boolean isValueValid = true;
		
		try {
			ValidatedInfo validatedInfo = new ValidatedInfo();
	        ValidationState validationState = new ValidationState();
	        validationState.setTypeValidatorHelper(TypeValidatorHelper.getInstance(Constants.SCHEMA_VERSION_1_1));    		
			// attempt to validate the value with the simpleType
			simplType.validate(value, validationState, validatedInfo);
	    } 
		catch(InvalidDatatypeValueException ex){
			isValueValid = false;
	    }
		
		return isValueValid;
		
	} // isValueValidForSimpleType

} // class XPath20TypeHelper
