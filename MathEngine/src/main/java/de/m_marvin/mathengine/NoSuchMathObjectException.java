package de.m_marvin.mathengine;

public class NoSuchMathObjectException extends MathematicalExpressionException {
	
	private static final long serialVersionUID = 6174709444036178828L;

	public NoSuchMathObjectException(String msg) {
		super(msg);
	}

	public NoSuchMathObjectException(Throwable cause) {
		super(cause);
	}

	public NoSuchMathObjectException(String msg, Throwable cause) {
		super(msg, cause);
	}
	
}
