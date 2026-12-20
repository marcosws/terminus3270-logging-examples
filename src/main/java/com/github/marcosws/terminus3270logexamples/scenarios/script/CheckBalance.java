package com.github.marcosws.terminus3270logexamples.scenarios.script;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.github.marcosws.terminus3270logexamples.utils.ConfigFakeS3270;

import io.github.marcosws.terminus3270.S3270Emulator;
import io.github.marcosws.terminus3270.S3270Session;
import io.github.marcosws.terminus3270.components.CursorPosition;
import io.github.marcosws.terminus3270.enums.EmulatorMode;
import io.github.marcosws.terminus3270.enums.PFKey;
import io.github.marcosws.terminus3270.logger.TerminusLogger;


public class CheckBalance {
	
	public void checkBalanceExecution(TerminusLogger logger) throws IOException {
		
		
		ConfigFakeS3270.configSetup(CheckBalance.class);
		String path = System.getProperty("s3270.path");
		
		/*
		S3270Session session = new S3270Session();                          // <- uses default s3270 and NoOp Logger
		S3270Session session = new S3270Session(logger);                    // <- uses default s3270 and customize logger
		S3270Session session = new S3270Session(List.of(path), Map.of());   // <- uses customize s3270, ws3270 .. and NoOp Logger
		*/
		
		S3270Session session = new S3270Session(List.of(path), Map.of(), logger);
		S3270Emulator emulator = new S3270Emulator(session, EmulatorMode.HEADLESS_MODE);
		
		emulator.getSession().connect("fake", "23");
		System.out.println(emulator.asciiScreen());
		emulator.sendTextByLabel("Userid:", "TESTE"); 
		emulator.tab(); 
		emulator.sendTextByLabel("Password:", "1234");
		System.out.println(emulator.asciiScreen());
		emulator.enter();
		System.out.println(emulator.asciiScreen());
		String option = emulator.getTextBeforeField("- SALDO", 3);
		emulator.sendTextByLabel("Opcao ==>", option.trim());
		System.out.println(emulator.asciiScreen());
		emulator.enter();
		
		System.out.println("GET TEXT FROM POSITION: [" + emulator.getText(new CursorPosition(2, 26), 17) + "]"); 
		
		System.out.println("Conta: " + emulator.getTextFromField("Conta:", 20));
		System.out.println("Titular: " + emulator.getTextFromField("Titular:", 20));
		System.out.println("Saldo atual: " + emulator.getTextFromField("Saldo atual:", 20));
		System.out.println("Limite: " + emulator.getTextFromField("Limite:", 20));
		System.out.println("Status: " + emulator.getTextFromField("Status:", 20));
		
		System.out.println(emulator.asciiScreen());
		emulator.pressPF(PFKey.PF3); 
		System.out.println(emulator.asciiScreen());

		emulator.pressPF(PFKey.PF3);
		System.out.println(emulator.asciiScreen());

		emulator.pauseScript(); // No action with EmulatorMode.HEADLESS_MODE or default contructor S3270Emulator();
		
		emulator.getSession().disconnect(); // Disconnect session
		emulator.getSession().quit(); // Exit session 

	}
	
}
