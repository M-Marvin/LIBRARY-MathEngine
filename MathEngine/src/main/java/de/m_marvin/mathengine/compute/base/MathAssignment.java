package de.m_marvin.mathengine.compute.base;

import de.m_marvin.mathengine.parsing.MathInfixParser.TokenType;

public interface MathAssignment extends MathObject {

	@Override
	default TokenType textType() {
		return TokenType.LABEL; // never really needed, here for consistency with functions and variables
	}
	
}
