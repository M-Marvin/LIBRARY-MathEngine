package de.m_marvin.mathengine.compute.base;

import de.m_marvin.mathengine.parsing.MathInfixParser.TokenType;

public interface MathExpression extends MathObject {
	
	@Override
	default TokenType textType() {
		return TokenType.NUMERIC; // should never be needed, here for consistency
	}
	
}
