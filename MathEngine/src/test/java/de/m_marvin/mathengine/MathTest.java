package de.m_marvin.mathengine;

import java.util.LinkedHashMap;
import java.util.Map;

import de.m_marvin.mathengine.compute.stackeval.StackMathText;
import de.m_marvin.mathengine.compute.stackeval.StackMathText.EvaluationStack;
import de.m_marvin.mathengine.parsing.MathInfixParser;

public class MathTest {
	
	public static void main(String[] args) {
		
		/**
		 * 
		 * p_A := atan( R_A )
		 * p_B := atan( R_B )
		 * 
		 * p := ( p_A + p_B ) / 2
		 * d := r / cos( ( p_A - p_B ) / 2 )
		 * s := sign( p_A - p_B )
		 * x_M := -s * d * cos( p )
		 * y_M := s * d * sin( p )
		 * 
		 * tran(x) := y_M - s * sqrt( r ^ 2 - ( x - x_M ) ^ 2 )
		 * 
		 * tran( 0 )
		 * 
		 */
		
//		{
//			
//			text.defineAssignment("p_A", null, null, text.makeExpression(text.makeVariable("R_A"), text.makeFunction("atan")));
//			text.defineAssignment("p_B", null, null, text.makeExpression(text.makeVariable("R_B"), text.makeFunction("atan")));
//			
//			text.defineAssignment("p", null, null, text.makeExpression(text.makeVariable("p_A"), text.makeVariable("p_B"), text.makeOperator("+"), text.makeLiteral(2), text.makeOperator("/")));
//			text.defineAssignment("d", null, null, text.makeExpression(text.makeVariable("r"), text.makeVariable("p_A"), text.makeVariable("p_B"), text.makeOperator("-"), text.makeLiteral(2), text.makeOperator("/"), text.makeFunction("cos"), text.makeOperator("/")));
//			text.defineAssignment("s", null, null, text.makeExpression(text.makeVariable("p_A"), text.makeVariable("p_B"), text.makeFunction("sign")));
//			text.defineAssignment("x_M", null, null, text.makeExpression(text.makeLiteral(0), text.makeVariable("s"), text.makeOperator("-"), text.makeVariable("d"), text.makeOperator("*"), text.makeVariable("p"), text.makeFunction("cos"), text.makeOperator("*")));
//			text.defineAssignment("y_M", null, null, text.makeExpression(text.makeVariable("s"), text.makeVariable("d"), text.makeOperator("*"), text.makeVariable("p"), text.makeFunction("sin"), text.makeOperator("*")));
//			
//			text.defineFunction("tran", List.of("x"), text.makeExpression(text.makeVariable("y_M"), text.makeVariable("s"), text.makeVariable("r"), text.makeLiteral(2), text.makeOperator("^"), text.makeVariable("x"), text.makeVariable("x_M"), text.makeOperator("-"), text.makeLiteral(2), text.makeOperator("^"), text.makeOperator("-"), text.makeFunction("sqrt"), text.makeOperator("*"), text.makeOperator("-")));
//			
//			text.defineResult(text.makeExpression(text.makeLiteral(0), text.makeFunction("tran")));
//			
//		}
		
//		{
//
//			text.defineAssignment("p_A", null, null, parser.parseInfixExpression(text, "atan( R_A )"));
//			text.defineAssignment("p_B", null, null, parser.parseInfixExpression(text, "atan( R_B )"));
//			
//			text.defineAssignment("p", null, null, parser.parseInfixExpression(text, "( p_A + p_B ) / 2"));
//			text.defineAssignment("d", null, null, parser.parseInfixExpression(text, "r / cos( ( p_A - p_B ) / 2 )"));
//			text.defineAssignment("s", null, null, parser.parseInfixExpression(text, "sign( p_A - p_B )"));
//			text.defineAssignment("x_M", null, null, parser.parseInfixExpression(text, "-s * d * cos( p )"));
//			text.defineAssignment("y_M", null, null, parser.parseInfixExpression(text, "s * d * sin( p )"));
//			
//			text.defineFunction("tran", List.of("x"), parser.parseInfixExpression(text, "y_M - s * sqrt( r ^ 2 - ( x - x_M ) ^ 2 )"));
//			
//			text.defineResult(parser.parseInfixExpression(text, "tran( 0 )"));
//			
//		}
		
//		{
//			
//			parser.parseInfixTextLine(text, "p_A := atan( R_A )");
//			parser.parseInfixTextLine(text, "p_B := atan( R_B )");
//			
//			parser.parseInfixTextLine(text, "p := ( p_A + p_B ) / 2");
//			parser.parseInfixTextLine(text, "d := r / cos( ( p_A - p_B ) / 2 )");
//			parser.parseInfixTextLine(text, "s := sign( p_A - p_B )");
//			parser.parseInfixTextLine(text, "x_M := -s * d * cos( p )");
//			parser.parseInfixTextLine(text, "y_M := s * d * sin( p )");
//			
//			parser.parseInfixTextLine(text, "tran(x) := y_M - s * sqrt( r ^ 2 - ( x - x_M ) ^ 2 )");
//			
//			parser.parseInfixTextLine(text, "tran( 0 )");
//			
//		}
		
		// construction of model instance

		StackMathText text = new StackMathText();
		var parser = MathInfixParser.forText(text);
		
		text.addStandardOperators();
		text.addStandardFunctions();
		text.addStandardConstants();
		
		{	// tick block (between simulation ticks if a parameter was changed)
		
			parser.parseInfixText(text, 
					  "p_A := atan( R_A );"
					+ "p_B := atan( R_B );"
					
					+ "p := ( p_A + p_B ) / 2;"
					+ "d := r / cos( ( p_A - p_B ) / 2 );"
					+ "s := sign( p_A - p_B );"
					+ "x_M := -s * d * cos( p );"
					+ "y_M := s * d * sin( p );"
					
					+ "tran(x) := y_M - s * sqrt( r ^ 2 - ( x - x_M ) ^ 2 );"
			);
						
		}
		
		StackMathText text2 = text.copyOps();
		
		{	// sub-tick block (before every sub-stick after the vectors have changed)
			
			parser.parseInfixText(text2, 
					  "vp := vp_B - vp_B;"
					+ "lcm_I lcm_G[vp] := tran(vp);"
			);
			
		}
		
		EvaluationStack evalstack = new EvaluationStack();
		
		// parameters have changed (between ticks) or element initializing

		Map<String, Double> initialParameters = new LinkedHashMap<>();
		initialParameters.put("R_A", 10.0);
		initialParameters.put("R_B", 0.1);
		initialParameters.put("r", 2.0);
		evalstack.pushVariables(initialParameters);

		text.evaluate(evalstack, null); // will compute all variables only dependent on parameters of element
		
		// solver attempt, sub-tick

		Map<String, Double> vectorParameters = new LinkedHashMap<>();
		vectorParameters.put("vp_A", 2.0);
		vectorParameters.put("vp_B", 0.5);
		evalstack.pushVariables(vectorParameters);

		text2.evaluate(evalstack, null); // will compute all variables dependent on vector values
		
		// matrix construction
		
		System.out.println(evalstack.readVariable("lcm_I") + " | " + evalstack.readVariable("lcm_G"));
		
	}
	
}
