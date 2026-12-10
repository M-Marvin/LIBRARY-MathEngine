package de.m_marvin.mathengine.compute.base;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * The math text holds all defined variable assignments, function definitions and optionally one expression which defines its result during evaluation.
 * @param <C> The type of the context to pass along during evaluation time
 * @param <A> The type of the assignment math object
 * @param <F> The type of the function math object
 * @param <X> The type of the operator math object
 * @param <O> The type of the base math object
 */
public interface MathText<C extends MathText.EvaluationContext, A extends MathAssignment, F extends MathFunction, X extends MathOperator, O extends MathObject> {
	
	/**
	 * Adds all the standard operators to this context.
	 */
	public void addStandardOperators();
	
	/**
	 * Adds all the standard constants to this context.
	 */
	public void addStandardConstants();
	
	/**
	 * Adds all the standard functions to this context.
	 */
	public void addStandardFunctions();
	
	/**
	 * Create a new instance of this math text object with the same registry entries (functions and operands).<br>
	 * The copy will hold the same math objects, no copies, but will use its own list and map instances and will not reflect changes to the original.<br>
	 * The copy will <b>not</b> hold any assignments or expressions from this instance.
	 * @return a complete and independent copy of this math text registry
	 */
	public MathText<C, A, F, X, O> copyOps();
	
	/**
	 * Get or construct a literal term
	 * @param value value of the term
	 * @return the newly constructed term
	 */
	public O makeLiteral(double value);
	
	/**
	 * Get or construct a variable term, its value will be determined by the variable map at evaluation time
	 * @param name the name of the variable
	 * @return the newly constructed term
	 */
	public O makeVariable(String name);
	
	/**
	 * Get an operator to process one or more operands from the evaluation stack
	 * @param symbol the symbol (name) of the operator
	 * @return the operator registered for the symbol
	 */
	public X makeOperator(String symbol);
	
	/**
	 * Get an function to preocess one or more parameters from the evaluation stack
	 * @param name the name of the function
	 * @return the function registered for the name
	 */
	public F makeFunction(String name);
	
	/**
	 * Construct a expression from the supplied objects in postfix notation
	 * @param postfix the expression postfix objects
	 * @return the newly constructed expression
	 */
	public O makeExpression(List<O> postfix);
	
	/**
	 * Construct a expression from the supplied objects in postfix notation
	 * @param postfix the expression postfix objects
	 * @return the newly constructed expression
	 */
	default public O makeExpression(@SuppressWarnings("unchecked") O... postfix) {
		return makeExpression(Arrays.asList(postfix));
	}
	
	/**
	 * Register a new operator or function for this math text instance
	 * @param object the object to register
	 */
	default public void registerObject(O object) {
		registerObjects(Collections.singleton(object));
	}

	/**
	 * Register a list of new operators and/or functions for this math text instance
	 * @param objects the objects to register
	 */
	public void registerObjects(Collection<O> objects);
	
	/**
	 * Construct and register a new function from an expression and its parameters
	 * @param name the name of the function
	 * @param parameters the parameter list of the function
	 * @param expression the expression of the fucntion
	 * @return the newly constructed function object after it has been registered for this math text instance
	 */
	public F defineFunction(String name, List<String> parameters, O expression);
	
	/**
	 * Construct and register a new assignment from an expression
	 * @param resultName the name of the variable receiving the expression value after evaluation, can be null if derivetiveName is not null
	 * @param derivetiveName the name of the variable receiving the expression partial derivative after evaluation, can be null if resultName is not null
	 * @param variable the variable for which to compute the partial derivative (can only be null if derivetiveName is also null)
	 * @param expression the expression of the assignment
	 * @return the newly constructed assignment object after it has been registered for this math text instance
	 */
	public A defineAssignment(String resultName, String derivetiveName, String variable, O expression);
	
	/**
	 * Register an expression as this math text instance's value, it determines the result if this text instance if evaluated
	 * @param expression the expression for this math text's result
	 * @return the expression after it has been registered to this math text instance
	 */
	public O defineResult(O expression);

	/**
	 * Result of an evaluation and derivation of an expression combined as an pair.
	 */
	public static record ValueAndDerivative(double value, double derivative) {}
	
	/**
	 * First evaluates and applies all assignments of this text instance, then registers all defined function in the context, lastly evaluates this text's expression if present, and returns its result.
	 * @param context the context to use during evaluation, existing functions and variable values will be used.
	 * @param variable the variable to compute the partial derivative for, can be null
	 * @return the result of this text's expression if present, an empty optional otherwise
	 */
	public Optional<ValueAndDerivative> evaluate(C context, String variable);
	
	/**
	 * The context to pass along when evaluating different math objects.<br>
	 * Stores variable values and other implementation-specific data.
	 */
	public static interface EvaluationContext {
		
		/**
		 * Read the current value of a variable.
		 * @param name name of the variable
		 * @return the value of the variable or null if the variable is not defined
		 */
		public Double readVariable(String name);
		
	}
	
}
