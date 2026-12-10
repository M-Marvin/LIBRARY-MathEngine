package de.m_marvin.mathengine.compute.base;

import de.m_marvin.mathengine.parsing.MathInfixParser.TokenType;

public interface MathObject {
	
	/**
	 * A string representation of the math object.<br>
	 * This is different from {@link Object#toString()} because its value has relevance during parsing of math text from a character stream.<br>
	 * Functions for example return their name followed by two parentheses to identify them self.
	 * @return
	 */
	public String str();

	/**
	 * Returns the {@link TokenType} of this math object, which influences how it is handled during parsing of math text from a character stream.
	 * @return The type of this term
	 */
	public TokenType textType();
	
	/**
	 * A placeholder object which is used during parsing to mark where a bracket was opened.
	 * No {@link TokenType#STRUCTURE} type terms will ever show up in the final expression.
	 */
	public static final MathObject BRACKET_PLACEHOLDER = new MathObject() {
		
		@Override
		public String str() {
			return "(";
		}
		
		@Override
		public TokenType textType() {
			return TokenType.STRUCTURE;
		}
		
		@Override
		public String toString() {
			return "Placeholder{ ( }";
		}
		
	};
	
	/**
	 * A placeholder object which is used during parsing to mark where a implicit bracket was opened.
	 * No {@link TokenType#STRUCTURE} type terms will ever show up in the final expression.
	 */
	public static final MathObject IMPLICIT_BRACKET_PLACEHOLDER = new MathObject() {
		
		@Override
		public String str() {
			return "#";
		}

		@Override
		public TokenType textType() {
			return TokenType.STRUCTURE;
		}

		@Override
		public String toString() {
			return "Placeholder{ # }";
		}
		
	};
	
}
