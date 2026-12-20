package com.github.marcosws.terminus3270logexamples.scenarios;

import java.io.IOException;

import com.github.marcosws.terminus3270logexamples.scenarios.script.CheckBalance;

import io.github.marcosws.terminus3270.logger.NoOpTerminusLogger;
import io.github.marcosws.terminus3270.logger.TerminusLogger;

public class CheckBalanceLoggerNoOp {
	
	public CheckBalanceLoggerNoOp() throws IOException {
		
		TerminusLogger NoOpLogger = NoOpTerminusLogger.INSTANCE;
		CheckBalance checkBalance = new CheckBalance();
		checkBalance.checkBalanceExecution(NoOpLogger);
		
	}

}
