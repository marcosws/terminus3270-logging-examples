package com.github.marcosws.terminus3270logexamples;

import java.io.IOException;

import com.github.marcosws.terminus3270logexamples.scenarios.ChechBalanceWithSlf4j;
import com.github.marcosws.terminus3270logexamples.scenarios.CheckBalanceLoggerNoOp;
import com.github.marcosws.terminus3270logexamples.scenarios.CheckBalanceWithLog4j2;



public class ExecuteCheckBalance {

	public static void main(String[] args) throws IOException {
		
		new ChechBalanceWithSlf4j();
		
		new CheckBalanceWithLog4j2();
		
		new CheckBalanceLoggerNoOp();

	}

}
