package de.m_marvin.mathengine.compute.stackeval;

import de.m_marvin.mathengine.compute.base.MathObject;
import de.m_marvin.mathengine.compute.stackeval.StackMathText.EvaluationStack;

public abstract class StackMathObject implements MathObject {
	
	public abstract void evaluate(EvaluationStack stack, String variable);
	
}
