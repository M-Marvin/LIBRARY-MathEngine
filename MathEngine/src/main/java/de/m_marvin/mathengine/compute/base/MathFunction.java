package de.m_marvin.mathengine.compute.base;

import de.m_marvin.mathengine.parsing.MathInfixParser.TokenType;

public interface MathFunction extends MathObject {

	@Override
	default TokenType textType() {
		return TokenType.LABEL; // appears under its name in parsed notations
	}
	
}
