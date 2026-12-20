package com.github.marcosws.terminus3270logexamples.scenarios;

import java.io.IOException;

import com.github.marcosws.terminus3270logexamples.loggerimpl.Log4j2TerminusLogger;
import com.github.marcosws.terminus3270logexamples.scenarios.script.CheckBalance;

import io.github.marcosws.terminus3270.logger.TerminusLogger;

public class CheckBalanceWithLog4j2 {
	
	public CheckBalanceWithLog4j2() throws IOException {
		
		TerminusLogger Log4j2Logger = new Log4j2TerminusLogger(CheckBalanceWithLog4j2.class);
		CheckBalance checkBalance = new CheckBalance();
		checkBalance.checkBalanceExecution(Log4j2Logger);
		
	}

}
