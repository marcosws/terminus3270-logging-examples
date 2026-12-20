package com.github.marcosws.terminus3270logexamples.scenarios;

import java.io.IOException;

import com.github.marcosws.terminus3270logexamples.loggerimpl.Slf4jTerminusLogger;
import com.github.marcosws.terminus3270logexamples.scenarios.script.CheckBalance;

import io.github.marcosws.terminus3270.logger.TerminusLogger;

public class ChechBalanceWithSlf4j {
	
	
	public ChechBalanceWithSlf4j() throws IOException {
		
		TerminusLogger Slf4JLogger = new Slf4jTerminusLogger(ChechBalanceWithSlf4j.class);
		CheckBalance checkBalance = new CheckBalance();
		checkBalance.checkBalanceExecution(Slf4JLogger);
		
	}

}
