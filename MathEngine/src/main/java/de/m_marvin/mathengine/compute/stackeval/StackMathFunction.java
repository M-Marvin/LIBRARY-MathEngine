package de.m_marvin.mathengine.compute.stackeval;

import java.util.Objects;

import de.m_marvin.mathengine.compute.base.MathFunction;

public abstract class StackMathFunction extends StackMathObject implements MathFunction {
	
	private final String name;
	
	public StackMathFunction(String name) {
		Objects.requireNonNull(name, "name");
		this.name = name;
	}
	
	@Override
	public String str() {
		return this.name + "()";
	}
	
	@Override
	public String toString() {
		return "Function{ " + str() + " }";
	}
	
}
