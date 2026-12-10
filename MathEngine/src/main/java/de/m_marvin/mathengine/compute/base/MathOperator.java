package de.m_marvin.mathengine.compute.base;

import de.m_marvin.mathengine.parsing.MathInfixParser.TokenType;

public interface MathOperator extends MathObject {
	
	/**
	 * The precedence level of this operator object
	 * @return a integer representing this operators precedence level
	 */
	public int precedence();
	
	/**
	 * Returns true if the operator is left associative
	 * @return true if the operator is left associative
	 */
	public boolean leftAssociative();

	/**
	 * Weather this operator acts as an implicit opening bracket.<br>
	 * An implicit bracket acts like an normal bracket, except that it does not need to be closed explicitly, it is automatically closed at the end of the expression or when a surrounding bracket is closed.<br>
	 * Implicit brackets are used when the operator is followed by more than one argument, to allow separators to be used.
	 * @return
	 */
	public default boolean implicitBracket() {
		return false;
	}

	@Override
	default TokenType textType() {
		return TokenType.OPERATOR;
	}
	
}
